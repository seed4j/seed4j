package com.seed4j.engine.source;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.seed4j.UnitTest;
import com.seed4j.api.error.MissingMandatoryValueException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.net.URL;
import java.net.URLClassLoader;
import java.net.URLConnection;
import java.net.URLStreamHandler;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

@UnitTest
class Seed4JModuleSourceTest {

  // characters a template path can hold but an URI path can't: front routes, spaces, fragments, escapes, non ASCII
  private static final String UNSAFE_PATH = "generator/routes/[slug]/My page #1 100%é.svelte.mustache";

  @Test
  void shouldReadFromFolderRoot(@TempDir Path root) throws IOException {
    write(root.resolve("generator/a.txt"), "folder");

    Seed4JModuleSource source = Seed4JModuleSource.rooted(root.toUri().toURL());

    assertThat(source.contains("/generator/a.txt")).isTrue();
    assertThat(source.read("/generator/a.txt")).hasValueSatisfying(content -> assertThat(new String(content, UTF_8)).isEqualTo("folder"));
    assertThat(source.contains("/generator/missing.txt")).isFalse();
    assertThat(source.read("/generator/missing.txt")).isEmpty();
  }

  @Test
  void shouldReadWindowsSeparatedPath(@TempDir Path root) throws IOException {
    write(root.resolve("generator/a.txt"), "folder");

    Seed4JModuleSource source = Seed4JModuleSource.rooted(root.toUri().toURL());

    assertThat(source.read("\\generator\\a.txt")).isPresent();
  }

  @Test
  void shouldReadFolderPathWithUriReservedCharacters(@TempDir Path root) throws IOException {
    write(root.resolve(UNSAFE_PATH), "folder");

    Seed4JModuleSource source = Seed4JModuleSource.rooted(root.toUri().toURL());

    assertThat(source.read("/" + UNSAFE_PATH)).hasValueSatisfying(content -> assertThat(new String(content, UTF_8)).isEqualTo("folder"));
  }

  @Test
  void shouldReadJarPathWithUriReservedCharacters(@TempDir Path folder) throws IOException {
    Path jar = jarWith(folder, UNSAFE_PATH, "jar");

    Seed4JModuleSource source = Seed4JModuleSource.rooted(jar.toUri().toURL());

    assertThat(source.read("/" + UNSAFE_PATH)).hasValueSatisfying(content -> assertThat(new String(content, UTF_8)).isEqualTo("jar"));
  }

  @Test
  void shouldReadFromJarRoot(@TempDir Path folder) throws IOException {
    Path jar = jarWith(folder, "generator/a.txt", "jar");

    Seed4JModuleSource source = Seed4JModuleSource.rooted(jar.toUri().toURL());

    assertThat(source.id().value()).isEqualTo(jar.toString());
    assertThat(source.read("/generator/a.txt")).hasValueSatisfying(content -> assertThat(new String(content, UTF_8)).isEqualTo("jar"));
    assertThat(source.read("/generator/missing.txt")).isEmpty();
  }

  @Test
  void shouldNotKeepJarOpenAfterReading(@TempDir Path folder) throws IOException {
    Path jar = jarWith(folder, "generator/a.txt", "first");
    Seed4JModuleSource source = Seed4JModuleSource.rooted(jar.toUri().toURL());
    assertThat(source.read("/generator/a.txt")).hasValueSatisfying(content -> assertThat(new String(content, UTF_8)).isEqualTo("first"));

    Files.delete(jar);
    jarWith(folder, "generator/a.txt", "second");

    assertThat(source.read("/generator/a.txt")).hasValueSatisfying(content -> assertThat(new String(content, UTF_8)).isEqualTo("second"));
  }

  @Test
  void shouldKeepJarUrlRoot(@TempDir Path folder) throws IOException {
    Path jar = jarWith(folder, "generator/a.txt", "jar");
    URL jarUrl = URI.create("jar:" + jar.toUri() + "!/").toURL();

    Seed4JModuleSource source = Seed4JModuleSource.rooted(jarUrl);

    assertThat(source.id().value()).isEqualTo(jar.toString());
    assertThat(source.read("/generator/a.txt")).isPresent();
  }

  @Test
  void shouldWrapNestedJarRootAsJarUrl() throws IOException {
    URL nested = URL.of(URI.create("nested:/app/seed4j.jar/!BOOT-INF/lib/seed4j-core-modules.jar"), new UnusedStreamHandler());

    Seed4JModuleSource source = Seed4JModuleSource.rooted(nested);

    assertThat(source.id().value()).isEqualTo("jar:nested:/app/seed4j.jar/!BOOT-INF/lib/seed4j-core-modules.jar!/");
  }

  @Test
  void shouldGroupClasspathFoldersInOneSource() {
    Seed4JModuleSource source = Seed4JModuleSource.of(Seed4JModuleSourceTest.class);

    assertThat(source.id()).isEqualTo(new Seed4JModuleSourceId("folders"));
    assertThat(source.toString()).startsWith("folders (").contains("/test-classes/").contains("/classes/");
    assertThat(source.read("/generator/dependencies/pom.xml")).as("test resource").isPresent();
    assertThat(source.read("/generator/buildtool/gradle/buildSrc/settings.gradle.kts.mustache")).as("main resource").isPresent();
  }

  @Test
  void shouldIdentifyJarSourceByJarRoot() {
    Seed4JModuleSource source = Seed4JModuleSource.of(Test.class);

    assertThat(Path.of(source.id().value())).isAbsolute();
    assertThat(source.id().value()).contains("junit-jupiter-api").endsWith(".jar");
    assertThat(source).hasToString(source.id().value());
  }

  @Test
  void shouldReadResourcesFolderSplitFromClassesFolder(@TempDir Path classes, @TempDir Path resources) throws IOException {
    write(resources.resolve("generator/a.txt"), "resources");

    try (URLClassLoader loader = new URLClassLoader(new URL[] { classes.toUri().toURL(), resources.toUri().toURL() }, null)) {
      Seed4JModuleSource source = Seed4JModuleSource.folders(loader, classes.toUri().toURL());

      assertThat(source.id()).isEqualTo(new Seed4JModuleSourceId("folders"));
      assertThat(source.read("/generator/a.txt")).hasValueSatisfying(content ->
        assertThat(new String(content, UTF_8)).isEqualTo("resources")
      );
      assertThat(source.read("/generator/missing.txt")).isEmpty();
    }
  }

  @Test
  void shouldReadProviderFolderNotListedByClassLoader(@TempDir Path classes, @TempDir Path other) throws IOException {
    write(classes.resolve("generator/a.txt"), "classes");

    try (URLClassLoader loader = new URLClassLoader(new URL[] { other.toUri().toURL() }, null)) {
      Seed4JModuleSource source = Seed4JModuleSource.folders(loader, classes.toUri().toURL());

      assertThat(source.read("/generator/a.txt")).isPresent();
    }
  }

  @Test
  void shouldUseClasspathSourceInNativeImage() {
    Seed4JModuleSource source = Seed4JModuleSource.of(Seed4JModuleSourceTest.class, "runtime");

    assertThat(source.id()).isEqualTo(new Seed4JModuleSourceId("classpath"));
    assertThat(source.read("/generator/dependencies/pom.xml")).isPresent();
  }

  @Test
  void shouldFallBackToClasspathSourceWithoutCodeSource() {
    Seed4JModuleSource source = Seed4JModuleSource.of(String.class);

    assertThat(source.id()).isEqualTo(new Seed4JModuleSourceId("classpath"));
    assertThat(source.read("/generator/dependencies/pom.xml")).isPresent();
    assertThat(source.read("/generator/missing.txt")).isEmpty();
  }

  @Test
  void shouldFallBackToProviderClassLoaderWithoutCodeSourceLocation() throws IOException {
    Class<?> probe = new LocationlessClassLoader().defineProbe();

    Seed4JModuleSource source = Seed4JModuleSource.of(probe);

    assertThat(source.id()).isEqualTo(new Seed4JModuleSourceId("classpath"));
    assertThat(source.read("generator/dependencies/pom.xml")).isPresent();
  }

  @Test
  void shouldReadFromClasspathSource() {
    Seed4JModuleSource source = Seed4JModuleSource.classpath(Thread.currentThread().getContextClassLoader());

    assertThat(source.contains("/generator/dependencies/pom.xml")).isTrue();
  }

  @Test
  void shouldNotBuildSourceIdWithoutValue() {
    assertThatThrownBy(() -> new Seed4JModuleSourceId(" ")).isInstanceOf(MissingMandatoryValueException.class);
  }

  @Test
  void shouldUseValueAsSourceIdString() {
    assertThat(new Seed4JModuleSourceId("my-source")).hasToString("my-source");
    assertThat(new Seed4JModuleSourceId("unknown")).isEqualTo(Seed4JModuleSourceId.UNKNOWN);
  }

  private static final class Probe {}

  // defines a class without protection domain: its code source has no location
  private static final class LocationlessClassLoader extends ClassLoader {

    private LocationlessClassLoader() {
      super(Seed4JModuleSourceTest.class.getClassLoader());
    }

    private Class<?> defineProbe() throws IOException {
      try (InputStream input = getParent().getResourceAsStream(Probe.class.getName().replace('.', '/') + ".class")) {
        byte[] bytes = input.readAllBytes();
        return defineClass(Probe.class.getName(), bytes, 0, bytes.length);
      }
    }
  }

  // Spring Boot registers the "nested" protocol in an executable jar: this test only needs to build such an URL
  private static final class UnusedStreamHandler extends URLStreamHandler {

    @Override
    protected URLConnection openConnection(URL url) {
      throw new UnsupportedOperationException();
    }
  }

  // The JDK keeps the jar files read through jar: URLs open in a cache: Windows can't delete the temporary folder until
  // the cached jar is closed
  private static Path jarWith(Path folder, String entry, String content) throws IOException {
    Path jar = folder.resolve("sample.jar");
    try (JarOutputStream output = new JarOutputStream(Files.newOutputStream(jar))) {
      output.putNextEntry(new JarEntry(entry));
      output.write(content.getBytes(UTF_8));
      output.closeEntry();
    }
    return jar;
  }

  private static void write(Path file, String content) throws IOException {
    Files.createDirectories(file.getParent());
    try (OutputStream output = Files.newOutputStream(file)) {
      output.write(content.getBytes(UTF_8));
    }
  }
}
