package com.seed4j.api.replacement;

import com.seed4j.api.Seed4JProjectFilePath;

public interface ContentReplacer {
  Seed4JProjectFilePath file();

  String apply(String content);

  void handleError(Throwable e);
}
