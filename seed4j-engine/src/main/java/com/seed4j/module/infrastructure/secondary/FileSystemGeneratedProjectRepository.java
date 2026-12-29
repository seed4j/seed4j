package com.seed4j.module.infrastructure.secondary;

import com.seed4j.api.GeneratedProjectRepository;
import com.seed4j.api.Seed4JFileMatcher;
import com.seed4j.api.Seed4JProjectFilePath;
import com.seed4j.api.Seed4JProjectFilesPaths;
import com.seed4j.api.error.Assert;
import com.seed4j.api.error.GeneratorException;
import com.seed4j.api.properties.Seed4JProjectFolder;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

public class FileSystemGeneratedProjectRepository implements GeneratedProjectRepository {

  @Override
  public Seed4JProjectFilesPaths list(Seed4JProjectFolder folder, Seed4JFileMatcher files) {
    Assert.notNull("folder", folder);
    Assert.notNull("files", files);

    try (Stream<Path> content = Files.walk(Path.of(folder.get()))) {
      return new Seed4JProjectFilesPaths(
        content
          .filter(file -> !Files.isDirectory(file))
          .map(Path::toString)
          .map(file -> file.substring(folder.get().length() + 1))
          .map(Seed4JProjectFilePath::new)
          .filter(files::match)
          .toList()
      );
    } catch (IOException e) {
      throw GeneratorException.technicalError(e.getMessage(), e);
    }
  }
}
