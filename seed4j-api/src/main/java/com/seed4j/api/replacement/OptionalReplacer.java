package com.seed4j.api.replacement;

import com.seed4j.api.error.Assert;

public record OptionalReplacer(ElementReplacer replacer, String updatedValue) {
  public OptionalReplacer {
    Assert.notNull("replacer", replacer);
    Assert.notNull("updatedValue", updatedValue);
  }

  public String apply(String content) {
    if (replacer.dontNeedReplacement(content, updatedValue())) {
      return content;
    }

    return replacer().replacement().apply(content, updatedValue());
  }
}
