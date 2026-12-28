package com.seed4j.module.infrastructure.secondary.source;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class SourceFolders {

  private SourceFolders() {}

  public static Seed4JModuleSource sourceWith(Path root, String... pathsAndContents) {
    try {
      for (int i = 0; i < pathsAndContents.length; i += 2) {
        Path file = root.resolve(pathsAndContents[i].substring(1));
        Files.createDirectories(file.getParent());
        Files.writeString(file, pathsAndContents[i + 1], UTF_8);
      }
      return Seed4JModuleSource.rooted(root.toUri().toURL());
    } catch (MalformedURLException e) {
      throw new IllegalStateException(e);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  public static Seed4JModuleSources.SourceContent content(Seed4JModuleSource source) {
    return new Seed4JModuleSources.SourceContent(source, List.of(), List.of());
  }
}
