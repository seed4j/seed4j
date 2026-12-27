package com.seed4j.module.infrastructure.secondary.source;

import static java.nio.charset.StandardCharsets.UTF_8;

import com.seed4j.module.domain.ProjectFiles;
import com.seed4j.module.domain.source.Seed4JModuleSourceId;
import com.seed4j.shared.error.domain.Assert;
import com.seed4j.shared.error.domain.GeneratorException;
import java.util.Collection;
import java.util.List;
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

  SourcedProjectFiles(Seed4JModuleSourceId own, List<Seed4JModuleSource> sources) {
    this.own = own;
    this.sources = sources;
  }

  @Override
  public String readString(String path) {
    return new String(readBytes(path), UTF_8);
  }

  @Override
  public byte[] readBytes(String path) {
    Assert.notBlank("path", path);

    List<Seed4JModuleSource> containing = sources
      .stream()
      .filter(source -> source.contains(path))
      .toList();
    if (containing.isEmpty()) {
      throw GeneratorException.technicalError("Can't find file: " + path);
    }

    Seed4JModuleSource first = containing.getFirst();
    if (!first.id().equals(own) && containing.size() > 1) {
      log.warn("{} found in several sources, using {}: {}", path, first, names(containing));
    }

    return first.read(path).orElseThrow();
  }

  private static String names(List<Seed4JModuleSource> sources) {
    return sources.stream().map(Seed4JModuleSource::toString).collect(Collectors.joining(", "));
  }

  @Override
  public Collection<String> findRecursivelyInPath(String path) {
    throw new UnsupportedOperationException("Files of module sources can't be listed");
  }
}
