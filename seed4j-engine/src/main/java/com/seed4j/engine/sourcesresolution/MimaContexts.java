package com.seed4j.engine.sourcesresolution;

import com.seed4j.engine.Seed4JDeclaredSource.MavenSource;
import com.seed4j.engine.Seed4JSourcesResolution;
import eu.maveniverse.maven.mima.context.Context;
import eu.maveniverse.maven.mima.context.ContextOverrides;
import eu.maveniverse.maven.mima.context.ContextOverrides.UpdatePolicy;
import eu.maveniverse.maven.mima.runtime.standalonestatic.StandaloneStaticRuntime;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.eclipse.aether.RepositoryException;
import org.eclipse.aether.artifact.Artifact;
import org.eclipse.aether.artifact.DefaultArtifact;
import org.eclipse.aether.graph.Dependency;
import org.eclipse.aether.resolution.ArtifactDescriptorRequest;
import org.eclipse.aether.resolution.ArtifactDescriptorResult;
import org.eclipse.aether.resolution.ArtifactRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

final class MimaContexts {

  static final String API_GROUP = "com.seed4j";
  static final String API_ARTIFACT = "seed4j-api";

  private static final Logger log = LoggerFactory.getLogger(MimaContexts.class);
  private static final String AGGREGATOR_PACKAGING = "pom";
  private static final Set<String> SOURCE_SCOPES = Set.of("", "compile", "runtime");

  private MimaContexts() {}

  static Context context(Seed4JSourcesResolution options) {
    return new StandaloneStaticRuntime().create(overrides(options).build());
  }

  /**
   * A context reading the metadata of the repositories again at each request, to see the versions just published.
   */
  static Context freshMetadataContext(Seed4JSourcesResolution options) {
    return new StandaloneStaticRuntime().create(overrides(options).metadataUpdatePolicy(UpdatePolicy.ALWAYS).build());
  }

  private static ContextOverrides.Builder overrides(Seed4JSourcesResolution options) {
    ContextOverrides.Builder overrides = ContextOverrides.create()
      .withUserSettings(true)
      .withUserSettingsXmlOverride(options.settings())
      .offline(options.offline());

    Path localRepository = options.localRepository();
    if (localRepository != null) {
      overrides.withLocalRepositoryOverride(localRepository);
    }

    return overrides;
  }

  static boolean isSeed4JApi(Artifact artifact) {
    return API_GROUP.equals(artifact.getGroupId()) && API_ARTIFACT.equals(artifact.getArtifactId());
  }

  /**
   * The seed4j-api version the pom of the given artifact depends on (its effective model: properties and parents applied).
   */
  static Optional<Seed4JApiVersion> apiVersion(Context context, Artifact artifact) throws RepositoryException {
    return context
      .repositorySystem()
      .readArtifactDescriptor(
        context.repositorySystemSession(),
        new ArtifactDescriptorRequest(artifact, context.remoteRepositories(), null)
      )
      .getDependencies()
      .stream()
      .map(Dependency::getArtifact)
      .filter(MimaContexts::isSeed4JApi)
      .findFirst()
      .map(dependency -> Seed4JApiVersion.parse(dependency.getVersion()));
  }

  /**
   * The sources grouped by the given coordinate when it is an aggregator (a pom with {@code pom} packaging, not relocated):
   * its direct dependencies of scope compile or runtime, not optional, in declaration order, at the versions of its
   * effective pom. Empty when the coordinate is not an aggregator.
   */
  static Optional<List<MavenSource>> aggregated(Context context, MavenSource source) throws RepositoryException {
    Artifact pom = new DefaultArtifact(source.groupId(), source.artifactId(), AGGREGATOR_PACKAGING, source.version());

    if (!isAggregator(context, pom)) {
      return Optional.empty();
    }

    ArtifactDescriptorResult descriptor = context
      .repositorySystem()
      .readArtifactDescriptor(context.repositorySystemSession(), new ArtifactDescriptorRequest(pom, context.remoteRepositories(), null));

    if (!descriptor.getRelocations().isEmpty()) {
      return Optional.empty();
    }

    return Optional.of(
      descriptor
        .getDependencies()
        .stream()
        .filter(dependency -> SOURCE_SCOPES.contains(dependency.getScope()) && !dependency.isOptional())
        .map(Dependency::getArtifact)
        .map(artifact -> new MavenSource(artifact.getGroupId(), artifact.getArtifactId(), artifact.getVersion()))
        .toList()
    );
  }

  private static boolean isAggregator(Context context, Artifact pom) throws RepositoryException {
    Path file = context
      .repositorySystem()
      .resolveArtifact(context.repositorySystemSession(), new ArtifactRequest(pom, context.remoteRepositories(), null))
      .getArtifact()
      .getPath();

    return AGGREGATOR_PACKAGING.equals(packaging(file));
  }

  /**
   * The packaging written in the pom itself (it is not inherited from a parent), empty when the pom can't be read: the
   * resolution of the source then reports it.
   */
  private static String packaging(Path pom) {
    try {
      Element project = factory().newDocumentBuilder().parse(pom.toFile()).getDocumentElement();
      NodeList children = project.getChildNodes();

      return IntStream.range(0, children.getLength())
        .mapToObj(children::item)
        .filter(child -> child.getNodeType() == Node.ELEMENT_NODE && "packaging".equals(child.getNodeName()))
        .map(child -> child.getTextContent().strip())
        .findFirst()
        .orElse("");
    } catch (ParserConfigurationException | SAXException | IOException e) {
      log.debug("Can't read the packaging of {}: {}", pom, e.getMessage());

      return "";
    }
  }

  private static DocumentBuilderFactory factory() throws ParserConfigurationException {
    DocumentBuilderFactory factory = DocumentBuilderFactory.newDefaultInstance();
    factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
    factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
    factory.setExpandEntityReferences(false);

    return factory;
  }

  static String repositories(Context context) {
    return context
      .remoteRepositories()
      .stream()
      .map(repository -> repository.getId() + " (" + repository.getUrl() + ")")
      .collect(Collectors.joining(", "));
  }
}
