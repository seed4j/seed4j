package com.seed4j.api.javabuildprofile;

public record BuildProfileId(String value) {
  @Override
  public String toString() {
    return value;
  }
}
