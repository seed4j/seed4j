package com.seed4j.engine.source;

import static java.nio.charset.StandardCharsets.UTF_8;

import com.seed4j.api.ProjectFiles;
import com.seed4j.api.error.Assert;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Reads the files of a module in its own source first, then in the other sources.
 */
class SourcedProjectFiles implements ProjectFiles {

  private static final Logger log = LoggerFactory.getLogger(SourcedProjectFiles.class);

  private final Seed4JModuleSourceId own;
  private final List<Seed4JModuleSource> sources;
  private final ProjectFiles host;

  SourcedProjectFiles(Seed4JModuleSourceId own, List<Seed4JModuleSource> sources, ProjectFiles host) {
    this.own = own;
    this.sources = sources;
    this.host = host;
  }

  @Override
  public String readString(String path) {
    return new String(readBytes(path), UTF_8);
  }

  @Override
  public byte[] readBytes(String path) {
    Assert.notBlank("path", path);

    for (Seed4JModuleSource source : sources) {
      Optional<byte[]> content = source.read(path);
      if (content.isPresent()) {
        warnAmbiguous(path, source);

        return content.orElseThrow();
      }
    }

    return host.readBytes(path);
  }

  private void warnAmbiguous(String path, Seed4JModuleSource used) {
    if (used.id().equals(own)) {
      return;
    }

    List<Seed4JModuleSource> containing = sources
      .stream()
      .filter(source -> source == used || source.contains(path))
      .toList();
    if (containing.size() > 1) {
      log
        .atWarn()
        .setMessage("{} found in several sources, using {}: {}")
        .addArgument(path)
        .addArgument(used)
        .addArgument(() -> names(containing))
        .log();
    }
  }

  private static String names(List<Seed4JModuleSource> sources) {
    return sources.stream().map(Seed4JModuleSource::toString).collect(Collectors.joining(", "));
  }

  @Override
  public Collection<String> findRecursivelyInPath(String path) {
    throw new UnsupportedOperationException("Files of module sources can't be listed");
  }
}
