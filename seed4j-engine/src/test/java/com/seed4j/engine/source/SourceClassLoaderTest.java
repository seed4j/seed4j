package com.seed4j.engine.source;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.seed4j.UnitTest;
import com.seed4j.api.Seed4JModule;
import com.seed4j.api.Seed4JModuleSlug;
import com.seed4j.engine.source.fixture.Marker;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import javax.xml.parsers.DocumentBuilderFactory;
import org.apache.commons.lang3.StringUtils;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

@UnitTest
class SourceClassLoaderTest {

  private static final ClassLoader HOST = Seed4JModule.class.getClassLoader();

  @TempDir
  private Path folder;

  @Test
  void shouldLoadOwnClassesFirst() throws Exception {
    Path jar = SourceJars.jar(
      folder,
      "marker.jar",
      Map.of(
        Marker.class.getName(),
        """
        package com.seed4j.engine.source.fixture;

        public class Marker {

          public String origin() {
            return "source";
          }
        }
        """
      ),
      Map.of()
    );

    try (SourceClassLoader loader = loader(jar)) {
      Object marker = loader.loadClass(Marker.class.getName()).getConstructor().newInstance();

      assertThat(marker.getClass().getMethod("origin").invoke(marker)).isEqualTo("source");
      assertThat(new Marker().origin()).isEqualTo("host");
    }
  }

  @Test
  void shouldKeepLoadedClasses() throws Exception {
    Path jar = SourceJars.jar(folder, "kept.jar", Map.of("com.example.Kept", "package com.example; public class Kept {}"), Map.of());

    try (SourceClassLoader loader = loader(jar)) {
      Class<?> loaded = loader.loadClass("com.example.Kept");

      assertThat(loader.loadClass("com.example.Kept", true)).isSameAs(loaded);
    }
  }

  @Test
  void shouldShareSeed4JApiClassesWithHost() throws Exception {
    Path jar = SourceJars.jar(
      folder,
      "api-copy.jar",
      Map.of(Seed4JModuleSlug.class.getName(), "package com.seed4j.api; public class Seed4JModuleSlug {}"),
      Map.of()
    );

    try (SourceClassLoader loader = loader(jar)) {
      assertThat(loader.loadClass(Seed4JModuleSlug.class.getName())).isSameAs(Seed4JModuleSlug.class);
    }
  }

  @Test
  void shouldShareJdkClassesOutsideJavaPackages() throws Exception {
    String jdkClass = "javax/xml/parsers/DocumentBuilderFactory.class";
    byte[] bytes;
    try (InputStream input = Objects.requireNonNull(ClassLoader.getSystemResourceAsStream(jdkClass))) {
      bytes = input.readAllBytes();
    }
    Path jar = SourceJars.binaryJar(folder, "xml-apis.jar", Map.of(jdkClass, bytes));

    try (SourceClassLoader loader = loader(jar)) {
      assertThat(loader.loadClass(DocumentBuilderFactory.class.getName())).isSameAs(DocumentBuilderFactory.class);
    }
  }

  @Test
  void shouldLoadOwnClassesOfDefaultPackage() throws Exception {
    Path jar = SourceJars.jar(folder, "default-package.jar", Map.of("Unnamed", "public class Unnamed {}"), Map.of());

    try (SourceClassLoader loader = loader(jar)) {
      assertThat(loader.loadClass("Unnamed").getClassLoader()).isSameAs(loader);
    }
  }

  @Test
  void shouldShareLoggingClassesWithHost() throws Exception {
    Path jar = SourceJars.jar(
      folder,
      "slf4j-copy.jar",
      Map.of("org.slf4j.Logger", "package org.slf4j; public interface Logger {}"),
      Map.of()
    );

    try (SourceClassLoader loader = loader(jar)) {
      assertThat(loader.loadClass("org.slf4j.Logger")).isSameAs(org.slf4j.Logger.class);
    }
  }

  @Test
  void shouldLoadHostClassesMissingFromSource() throws Exception {
    Path jar = SourceJars.jar(folder, "empty.jar", Map.of(), Map.of("empty.txt", "empty"));

    try (SourceClassLoader loader = loader(jar)) {
      assertThat(loader.loadClass(StringUtils.class.getName())).isSameAs(StringUtils.class);
    }
  }

  @Test
  void shouldReadOwnResourcesFirst() throws Exception {
    Path jar = SourceJars.jar(folder, "resource.jar", Map.of(), Map.of("seed4j/marker.txt", "source"));

    try (SourceClassLoader loader = loader(jar)) {
      assertThat(read(loader.getResource("seed4j/marker.txt"))).isEqualTo("source");

      List<URL> resources = Collections.list(loader.getResources("seed4j/marker.txt"));
      assertThat(resources).hasSize(2);
      assertThat(read(resources.getFirst())).isEqualTo("source");
      assertThat(read(resources.getLast())).isEqualTo("host");
    }
  }

  @Test
  void shouldReadHostResourcesMissingFromSource() throws Exception {
    Path jar = SourceJars.jar(folder, "no-marker.jar", Map.of(), Map.of("other.txt", "other"));

    try (SourceClassLoader loader = loader(jar)) {
      assertThat(read(loader.getResource("seed4j/marker.txt"))).isEqualTo("host");
    }
  }

  @Test
  void shouldNotSeeOtherSources() throws Exception {
    Path first = SourceJars.jar(folder, "a.jar", Map.of("com.example.OnlyInA", "package com.example; public class OnlyInA {}"), Map.of());
    Path second = SourceJars.jar(folder, "b.jar", Map.of(), Map.of("b.txt", "b"));

    try (SourceClassLoader a = loader(first); SourceClassLoader b = loader(second)) {
      assertThat(a.loadClass("com.example.OnlyInA")).isNotNull();
      assertThatThrownBy(() -> b.loadClass("com.example.OnlyInA")).isInstanceOf(ClassNotFoundException.class);
    }
  }

  private static SourceClassLoader loader(Path jar) {
    return new SourceClassLoader(jar.getFileName().toString(), List.of(jar), HOST);
  }

  // without the JVM cache of jar files, which would keep the jar open
  private static String read(@Nullable URL resource) throws IOException {
    URLConnection connection = Objects.requireNonNull(resource).openConnection();
    connection.setUseCaches(false);

    try (InputStream input = connection.getInputStream()) {
      return new String(input.readAllBytes(), StandardCharsets.UTF_8);
    }
  }
}
