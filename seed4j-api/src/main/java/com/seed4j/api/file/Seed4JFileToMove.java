package com.seed4j.api.file;

import com.seed4j.api.Seed4JProjectFilePath;
import com.seed4j.api.error.Assert;

public record Seed4JFileToMove(Seed4JProjectFilePath source, Seed4JDestination destination) {
  public Seed4JFileToMove {
    Assert.notNull("source", source);
    Assert.notNull("destination", destination);
  }
}
