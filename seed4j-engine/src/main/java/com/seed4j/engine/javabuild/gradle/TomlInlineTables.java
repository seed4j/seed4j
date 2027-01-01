package com.seed4j.engine.javabuild.gradle;

/**
 * Spaces the braces of the inline tables like the Prettier TOML plugin does ({ key = "value" }), so that a catalog written by
 * Seed4J is already formatted. Empty inline tables and the braces in strings are kept as they are.
 */
final class TomlInlineTables {

  private static final char QUOTE = '"';
  private static final char ESCAPE = '\\';
  private static final char OPENING_BRACE = '{';
  private static final char CLOSING_BRACE = '}';
  private static final String EMPTY_INLINE_TABLE = "{}";

  private TomlInlineTables() {}

  static String withBraceSpaces(String toml) {
    StringBuilder result = new StringBuilder(toml.length());
    boolean inString = false;
    boolean escaped = false;

    for (int index = 0; index < toml.length(); index++) {
      char current = toml.charAt(index);

      if (!inString) {
        result.append(outOfString(toml, index));
        inString = current == QUOTE;
      } else if (escaped) {
        result.append(current);
        escaped = false;
      } else {
        result.append(current);
        escaped = current == ESCAPE;
        inString = current != QUOTE;
      }
    }

    return result.toString();
  }

  private static String outOfString(String toml, int index) {
    char current = toml.charAt(index);

    if (current == OPENING_BRACE && !toml.startsWith(EMPTY_INLINE_TABLE, index)) {
      return current + " ";
    }

    if (current == CLOSING_BRACE && !toml.startsWith(EMPTY_INLINE_TABLE, index - 1)) {
      return " " + current;
    }

    return String.valueOf(current);
  }
}
