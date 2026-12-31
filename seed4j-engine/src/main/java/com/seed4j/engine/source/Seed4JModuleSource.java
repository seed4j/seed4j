package com.seed4j.engine.source;

import static java.nio.charset.StandardCharsets.UTF_8;

import com.seed4j.api.error.Assert;
import com.seed4j.api.error.GeneratorException;
import com.seed4j.engine.shared.ExcludeFromGeneratedCodeCoverage;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.net.URLConnection;
import java.nio.file.Path;
import java.security.CodeSource;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.jspecify.annotations.Nullable;

/**
 * A source of modules: the jar or folder of a provider class, read from its root.
 */
public final class Seed4JModuleSource {

  private static final Seed4JModuleSourceId CLASSPATH_ID = new Seed4JModuleSourceId("classpath");
  private static final Seed4JModuleSourceId FOLDERS_ID = new Seed4JModuleSourceId("folders");
  private static final String NATIVE_IMAGE_PROPERTY = "org.graalvm.nativeimage.imagecode";
  private static final String SLASH = "/";
  private static final String HEX_DIGITS = "0123456789ABCDEF";
  // the unreserved characters of RFC 3986 and the path separator
  private static final String KEPT_IN_URI_PATH = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-._~/";

  private final Seed4JModuleSourceId id;
  private final String description;
  private final ResourceOpener opener;

  private Seed4JModuleSource(Seed4JModuleSourceId id, String description, ResourceOpener opener) {
    this.id = id;
    this.description = description;
    this.opener = opener;
  }

  @FunctionalInterface
  private interface ResourceOpener {
    @Nullable
    InputStream open(String relativePath) throws IOException;
  }

  /**
   * The source of the given provider type: the root of its jar, the folders of the classpath when it comes from a folder
   * (the project under development, whose classes and resources can be in several folders), or the classpath in a native
   * image (its code source is the executable) or when it has no location.
   */
  public static Seed4JModuleSource of(Class<?> providerType) {
    return of(providerType, System.getProperty(NATIVE_IMAGE_PROPERTY));
  }

  static Seed4JModuleSource of(Class<?> providerType, @Nullable String nativeImageCode) {
    Assert.notNull("providerType", providerType);

    CodeSource codeSource = providerType.getProtectionDomain().getCodeSource();
    if (nativeImageCode != null || codeSource == null || codeSource.getLocation() == null) {
      return classpath(classLoaderOf(providerType));
    }

    URL location = codeSource.getLocation();
    if (isFolder(location)) {
      return folders(classLoaderOf(providerType), location);
    }

    return rooted(location);
  }

  /**
   * One source made of the folders of the class loader and of the provider folder: classes and resources of the project
   * under development (main and test, or the split classes and resources folders of Gradle).
   */
  static Seed4JModuleSource folders(ClassLoader loader, URL providerFolder) {
    Set<URI> roots = new LinkedHashSet<>();
    roots.add(normalize(providerFolder));
    classpathFolders(loader).forEach(folder -> roots.add(normalize(folder)));

    String description = roots
      .stream()
      .map(URI::toString)
      .collect(Collectors.joining(", ", FOLDERS_ID + " (", ")"));
    return new Seed4JModuleSource(FOLDERS_ID, description, relativePath -> openFirst(roots, relativePath));
  }

  @ExcludeFromGeneratedCodeCoverage(reason = "The error handling is an hard to test implementation detail")
  private static List<URL> classpathFolders(ClassLoader loader) {
    try {
      return Collections.list(loader.getResources(""));
    } catch (IOException e) {
      throw GeneratorException.technicalError("Error listing the classpath folders: " + e.getMessage(), e);
    }
  }

  private static @Nullable InputStream openFirst(Collection<URI> roots, String relativePath) throws IOException {
    for (URI root : roots) {
      try {
        return toUrl(root, relativePath).openStream();
      } catch (FileNotFoundException e) {
        // not in this folder, try the next one
      }
    }

    return null;
  }

  private static boolean isFolder(URL location) {
    return "file".equals(location.getProtocol()) && location.toString().endsWith(SLASH);
  }

  private static ClassLoader classLoaderOf(Class<?> providerType) {
    ClassLoader loader = providerType.getClassLoader();
    if (loader == null) {
      return ClassLoader.getSystemClassLoader();
    }

    return loader;
  }

  public static Seed4JModuleSource rooted(URL root) {
    Assert.notNull("root", root);

    return rooted(root, readableLocation(normalize(root)));
  }

  /**
   * A source rooted at the given jar or folder, identified by the given name (a coordinate, for example).
   */
  public static Seed4JModuleSource rooted(URL root, String name) {
    return rooted(root, name, List.of());
  }

  /**
   * A source rooted at the given jar or folder, identified by the given name, whose files are read in its root, then in
   * the given dependencies (jars or folders), in this order.
   */
  public static Seed4JModuleSource rooted(URL root, String name, List<URL> dependencies) {
    Assert.notNull("root", root);
    Assert.notBlank("name", name);
    Assert.notNull("dependencies", dependencies);

    List<URI> roots = Stream.concat(Stream.of(root), dependencies.stream()).map(Seed4JModuleSource::normalize).toList();
    return new Seed4JModuleSource(new Seed4JModuleSourceId(name), name, relativePath -> openFirstUncached(roots, relativePath));
  }

  private static @Nullable InputStream openFirstUncached(List<URI> roots, String relativePath) throws IOException {
    for (URI root : roots) {
      try {
        return openUncached(toUrl(root, relativePath));
      } catch (FileNotFoundException e) {
        // not in this jar or folder, try the next one
      }
    }

    return null;
  }

  // the JVM cache of jar files would keep the jar open (and locked on Windows) as long as the JVM runs
  private static InputStream openUncached(URL resource) throws IOException {
    URLConnection connection = resource.openConnection();
    connection.setUseCaches(false);

    return connection.getInputStream();
  }

  // the path of the jar (a source is the root of a jar) or of the folder, instead of its percent-encoded URI
  private static String readableLocation(URI location) {
    String value = location.toString();
    if (value.startsWith("jar:file:")) {
      return Path.of(URI.create(value.substring("jar:".length(), value.indexOf("!/")))).toString();
    }

    if ("file".equals(location.getScheme())) {
      return Path.of(location).toString();
    }

    return value;
  }

  private static URI normalize(URL root) {
    String location = root.toString();

    if (location.startsWith("jar:")) {
      return URI.create(location);
    }

    if (isFolder(root)) {
      return URI.create(location);
    }

    return URI.create("jar:" + location + "!/");
  }

  public static Seed4JModuleSource classpath(ClassLoader classLoader) {
    Assert.notNull("classLoader", classLoader);

    return new Seed4JModuleSource(CLASSPATH_ID, CLASSPATH_ID.value(), classLoader::getResourceAsStream);
  }

  public Seed4JModuleSourceId id() {
    return id;
  }

  public boolean contains(String path) {
    return read(path).isPresent();
  }

  @ExcludeFromGeneratedCodeCoverage(reason = "The error handling is an hard to test implementation detail")
  public Optional<byte[]> read(String path) {
    Assert.notBlank("path", path);

    String relativePath = relative(path);
    try (InputStream input = opener.open(relativePath)) {
      if (input == null) {
        return Optional.empty();
      }

      return Optional.of(input.readAllBytes());
    } catch (FileNotFoundException e) {
      return Optional.empty();
    } catch (IOException e) {
      throw GeneratorException.technicalError("Error reading " + path + " from " + id + ": " + e.getMessage(), e);
    }
  }

  @ExcludeFromGeneratedCodeCoverage(reason = "The error handling is an hard to test implementation detail")
  private static URL toUrl(URI root, String relativePath) throws MalformedURLException {
    try {
      return new URI(root.toString() + encoded(relativePath)).toURL();
    } catch (URISyntaxException e) {
      throw new MalformedURLException(e.getMessage());
    }
  }

  // a resource path is not an URI path: escape each byte that is not kept as is
  private static String encoded(String relativePath) {
    StringBuilder encoded = new StringBuilder();

    for (byte character : relativePath.getBytes(UTF_8)) {
      if (KEPT_IN_URI_PATH.indexOf(character) >= 0) {
        encoded.append((char) character);
      } else {
        encoded
          .append('%')
          .append(HEX_DIGITS.charAt((character >> 4) & 0xF))
          .append(HEX_DIGITS.charAt(character & 0xF));
      }
    }

    return encoded.toString();
  }

  private static String relative(String path) {
    String slashed = path.replace("\\", SLASH);

    if (slashed.startsWith(SLASH)) {
      return slashed.substring(1);
    }

    return slashed;
  }

  @Override
  public String toString() {
    return description;
  }
}
