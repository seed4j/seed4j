package com.seed4j.api.properties;

import com.seed4j.api.error.Assert;
import java.util.stream.Stream;

public enum SpringConfigurationFormat {
  YAML("yaml"),
  PROPERTIES("properties");

  private final String format;

  SpringConfigurationFormat(String format) {
    Assert.notNull(format, "format");

    this.format = format;
  }

  public static SpringConfigurationFormat from(String input) {
    return Stream.of(values())
      .filter(configFormat -> configFormat.format.equals(input))
      .findFirst()
      .orElseThrow(() -> new IllegalArgumentException("Invalid SpringConfigurationFormat: " + input));
  }

  public String get() {
    return format;
  }
}
