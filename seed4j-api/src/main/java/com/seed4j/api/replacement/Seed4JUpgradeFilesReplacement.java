package com.seed4j.api.replacement;

import com.seed4j.api.Seed4JFileMatcher;
import com.seed4j.api.error.Assert;

public record Seed4JUpgradeFilesReplacement(Seed4JFileMatcher files, ElementReplacer replacer, String replacement) {
  public Seed4JUpgradeFilesReplacement {
    Assert.notNull("files", files);
    Assert.notNull("replacer", replacer);
    Assert.notNull("replacement", replacement);
  }
}
