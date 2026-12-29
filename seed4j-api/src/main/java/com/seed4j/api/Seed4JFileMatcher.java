package com.seed4j.api;

@FunctionalInterface
public interface Seed4JFileMatcher {
  boolean match(Seed4JProjectFilePath path);
}
