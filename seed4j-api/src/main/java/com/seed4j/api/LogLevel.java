package com.seed4j.api;

public enum LogLevel {
  OFF,
  ERROR,
  WARN,
  INFO,
  DEBUG,
  TRACE,
  ALL;

  public String value() {
    return name();
  }
}
