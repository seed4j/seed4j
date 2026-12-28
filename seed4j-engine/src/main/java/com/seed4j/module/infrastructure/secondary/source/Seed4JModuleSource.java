package com.seed4j.module.infrastructure.secondary.source;

import static java.nio.charset.StandardCharsets.UTF_8;

import com.seed4j.module.domain.source.Seed4JModuleSourceId;
import com.seed4j.shared.error.domain.Assert;
import com.seed4j.shared.error.domain.GeneratorException;
import com.seed4j.shared.generation.domain.ExcludeFromGeneratedCodeCoverage;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.security.CodeSource;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

/**
 * A source of modules: the jar or folder of a provider class, read from its root.
 */
public final class Seed4JModuleSource {

  private static final Seed4JModuleSourceId CLASSPATH_ID = new Seed4JModuleSourceId("classpath");
  private static final String NATIVE_IMAGE_PROPERTY = "org.graalvm.nativeimage.imagecode";
  private static final String SLASH = "/";
  private static final String HEX_DIGITS = "0123456789ABCDEF";
  private static final String UNRESERVED_SYMBOLS = "-._~";

  private final Seed4JModuleSourceId id;
  private final ResourceOpener opener;

  private Seed4JModuleSource(Seed4JModuleSourceId id, ResourceOpener opener) {
    this.id = id;
    this.opener = opener;
  }

  @FunctionalInterface
  private interface ResourceOpener {
    @Nullable
    InputStream open(String relativePath) throws IOException;
  }

  /**
   * The source of the given provider type: the root of its code source, or the classpath in a native image (its code
   * source is the executable) or when it has no location.
   */
  public static Seed4JModuleSource of(Class<?> providerType) {
    return of(providerType, System.getProperty(NATIVE_IMAGE_PROPERTY));
  }

  static Seed4JModuleSource of(Class<?> providerType, @Nullable String nativeImageCode) {
    Assert.notNull("providerType", providerType);

    CodeSource codeSource = providerType.getProtectionDomain().getCodeSource();
    if (nativeImageCode != null || codeSource == null || codeSource.getLocation() == null) {
      return classpath(classLoaderOf(providerType));
    }

    return rooted(codeSource.getLocation());
  }

  private static ClassLoader classLoaderOf(Class<?> providerType) {
    ClassLoader loader = providerType.getClassLoader();
    if (loader == null) {
      return ClassLoader.getSystemClassLoader();
    }

    return loader;
  }

  public static Seed4JModuleSource rooted(URL root) {
    Assert.notNull("root", root);

    URI normalized = normalize(root);
    return new Seed4JModuleSource(new Seed4JModuleSourceId(normalized.toString()), relativePath ->
      toUrl(normalized, relativePath).openStream()
    );
  }

  private static URI normalize(URL root) {
    String location = root.toString();

    if (location.startsWith("jar:")) {
      return URI.create(location);
    }

    if ("file".equals(root.getProtocol()) && location.endsWith(SLASH)) {
      return URI.create(location);
    }

    return URI.create("jar:" + location + "!/");
  }

  public static Seed4JModuleSource classpath(ClassLoader classLoader) {
    Assert.notNull("classLoader", classLoader);

    return new Seed4JModuleSource(CLASSPATH_ID, classLoader::getResourceAsStream);
  }

  public Seed4JModuleSourceId id() {
    return id;
  }

  public boolean contains(String path) {
    return read(path).isPresent();
  }

  @ExcludeFromGeneratedCodeCoverage(reason = "The error handling is an hard to test implementation detail")
  public Optional<byte[]> read(String path) {
    Assert.notBlank("path", path);

    String relativePath = relative(path);
    try (InputStream input = opener.open(relativePath)) {
      if (input == null) {
        return Optional.empty();
      }

      return Optional.of(input.readAllBytes());
    } catch (FileNotFoundException e) {
      return Optional.empty();
    } catch (IOException e) {
      throw GeneratorException.technicalError("Error reading " + path + " from " + id + ": " + e.getMessage(), e);
    }
  }

  @ExcludeFromGeneratedCodeCoverage(reason = "The error handling is an hard to test implementation detail")
  private static URL toUrl(URI root, String relativePath) throws MalformedURLException {
    try {
      return new URI(root.toString() + encoded(relativePath)).toURL();
    } catch (URISyntaxException e) {
      throw new MalformedURLException(e.getMessage());
    }
  }

  // a resource path is not an URI path: escape each byte out of the unreserved characters (RFC 3986), keeping the separators
  private static String encoded(String relativePath) {
    StringBuilder encoded = new StringBuilder();

    for (byte character : relativePath.getBytes(UTF_8)) {
      if (character == '/' || isUnreserved(character)) {
        encoded.append((char) character);
      } else {
        encoded
          .append('%')
          .append(HEX_DIGITS.charAt((character >> 4) & 0xF))
          .append(HEX_DIGITS.charAt(character & 0xF));
      }
    }

    return encoded.toString();
  }

  private static boolean isUnreserved(byte character) {
    return (
      (character >= 'a' && character <= 'z')
      || (character >= 'A' && character <= 'Z')
      || (character >= '0' && character <= '9')
      || UNRESERVED_SYMBOLS.indexOf(character) >= 0
    );
  }

  private static String relative(String path) {
    String slashed = path.replace("\\", SLASH);

    if (slashed.startsWith(SLASH)) {
      return slashed.substring(1);
    }

    return slashed;
  }

  @Override
  public String toString() {
    return id.toString();
  }
}
