package com.seed4j.api.replacement;

import com.seed4j.api.Seed4JProjectFilePath;
import com.seed4j.api.error.Assert;

public record MandatoryFileReplacer(Seed4JProjectFilePath file, MandatoryReplacer replacement) implements ContentReplacer {
  public MandatoryFileReplacer {
    Assert.notNull("file", file);
    Assert.notNull("replacement", replacement);
  }

  @Override
  public String apply(String content) {
    return replacement().apply(content);
  }

  @Override
  public void handleError(Throwable e) {
    throw new MandatoryReplacementException(e);
  }
}
