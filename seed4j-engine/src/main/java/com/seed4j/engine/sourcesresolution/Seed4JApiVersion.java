package com.seed4j.engine.sourcesresolution;

import com.seed4j.api.Seed4JModule;
import com.seed4j.engine.shared.ExcludeFromGeneratedCodeCoverage;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Objects;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The major and minor version of seed4j-api: the patch and the qualifier don't change the compatibility of a source.
 */
public record Seed4JApiVersion(int major, int minor) {
  private static final Pattern VERSION = Pattern.compile("(\\d+)\\.(\\d+)(\\.\\d+)?(-[\\w.]+)?");
  private static final String HOST_VERSION_FILE = "/META-INF/seed4j-api.properties";

  public static Seed4JApiVersion parse(String version) {
    Matcher matcher = VERSION.matcher(version);
    if (!matcher.matches()) {
      throw new InvalidSeed4JApiVersionException(version);
    }

    return new Seed4JApiVersion(Integer.parseInt(matcher.group(1)), Integer.parseInt(matcher.group(2)));
  }

  /**
   * The version of the seed4j-api of the application running the engine.
   */
  public static Seed4JApiVersion host() {
    return parse(hostVersion());
  }

  @ExcludeFromGeneratedCodeCoverage(reason = "Reading a resource of the seed4j-api jar only fails on an I/O error of the system")
  private static String hostVersion() {
    try (InputStream input = Objects.requireNonNull(Seed4JModule.class.getResourceAsStream(HOST_VERSION_FILE))) {
      Properties properties = new Properties();
      properties.load(input);

      return properties.getProperty("version", "");
    } catch (IOException e) {
      throw new UncheckedIOException("Can't read " + HOST_VERSION_FILE + " of seed4j-api", e);
    }
  }

  /**
   * A source built with the given seed4j-api version can run with this one: same major, lower or equal minor.
   */
  public boolean accepts(Seed4JApiVersion source) {
    return major == source.major && source.minor <= minor;
  }

  @Override
  public String toString() {
    return major + "." + minor;
  }
}
