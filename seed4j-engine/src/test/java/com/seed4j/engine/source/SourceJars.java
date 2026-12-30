package com.seed4j.engine.source;

import static java.nio.charset.StandardCharsets.UTF_8;

import com.seed4j.api.Seed4JModule;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;
import org.apache.commons.lang3.StringUtils;
import org.jspecify.annotations.Nullable;

/**
 * Module sources built during the tests: Java sources compiled against seed4j-api, and resources.
 */
public final class SourceJars {

  private SourceJars() {}

  /**
   * A jar named {@code jarName} in {@code folder}, with the compiled classes (fully qualified class name to source code)
   * and the resources (path to content).
   */
  public static Path jar(Path folder, String jarName, Map<String, String> javaSources, Map<String, String> resources) {
    return pack(classesFolder(folder.resolve(jarName + "-classes"), javaSources, resources), folder.resolve(jarName));
  }

  /**
   * A jar named {@code jarName} in {@code folder} with the given files (path to content), as they are.
   */
  public static Path binaryJar(Path folder, String jarName, Map<String, byte[]> files) {
    Path content = folder.resolve(jarName + "-content");

    try {
      for (Map.Entry<String, byte[]> file : files.entrySet()) {
        Path target = content.resolve(file.getKey());
        Files.createDirectories(target.getParent());
        Files.write(target, file.getValue());
      }
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }

    return pack(content, folder.resolve(jarName));
  }

  private static Path pack(Path content, Path jar) {
    try (JarOutputStream output = new JarOutputStream(Files.newOutputStream(jar)); Stream<Path> files = Files.walk(content)) {
      for (Path file : files.filter(Files::isRegularFile).toList()) {
        output.putNextEntry(new JarEntry(content.relativize(file).toString().replace('\\', '/')));
        Files.copy(file, output);
        output.closeEntry();
      }
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }

    return jar;
  }

  /**
   * A classes folder (as {@code target/classes}) with the compiled classes and the resources.
   */
  public static Path classesFolder(Path folder, Map<String, String> javaSources, Map<String, String> resources) {
    try {
      Files.createDirectories(folder);
      compile(folder, javaSources);

      for (Map.Entry<String, String> resource : resources.entrySet()) {
        Path file = folder.resolve(resource.getKey());
        Files.createDirectories(file.getParent());
        Files.writeString(file, resource.getValue(), UTF_8);
      }
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }

    return folder;
  }

  /**
   * The source code of a module provider class: a module {@code slug} without properties, building an empty module.
   */
  public static String moduleProvider(String className, String slug) {
    int lastDot = className.lastIndexOf('.');

    return """
    package %s;

    import com.seed4j.api.Seed4JModule;
    import com.seed4j.api.resource.Seed4JModuleRank;
    import com.seed4j.api.resource.Seed4JModuleResource;
    import com.seed4j.api.resource.Seed4JModuleResourceProvider;
    import com.seed4j.api.resource.Seed4JModuleServices;
    import com.seed4j.api.resource.Seed4JModuleSlugFactory;

    public class %s implements Seed4JModuleResourceProvider {

      @Override
      public Seed4JModuleResource get(Seed4JModuleServices services) {
        return Seed4JModuleResource.builder()
          .slug(new Seed4JModuleSlugFactory() {
            @Override
            public String get() {
              return "%s";
            }

            @Override
            public Seed4JModuleRank rank() {
              return Seed4JModuleRank.RANK_D;
            }
          })
          .withoutProperties()
          .apiDoc("Loaded", "Loaded module %s")
          .standalone()
          .tags("loaded")
          .factory(properties -> Seed4JModule.moduleBuilder(properties).build());
      }
    }
    """.formatted(className.substring(0, lastDot), className.substring(lastDot + 1), slug, slug);
  }

  /**
   * The {@code META-INF/services} file declaring the given implementations of a service.
   */
  public static Map.Entry<String, String> services(Class<?> service, String... implementations) {
    return Map.entry("META-INF/services/" + service.getName(), String.join("\n", implementations) + "\n");
  }

  private static void compile(Path output, Map<String, String> javaSources) throws IOException {
    if (javaSources.isEmpty()) {
      return;
    }

    Path sourcesFolder = Files.createTempDirectory("seed4j-source-jar-");
    List<String> arguments = new ArrayList<>(List.of("-d", output.toString(), "-classpath", classpath(), "-proc:none"));
    for (Map.Entry<String, String> source : javaSources.entrySet()) {
      Path file = sourcesFolder.resolve(source.getKey().replace('.', '/') + ".java");
      Files.createDirectories(file.getParent());
      Files.writeString(file, source.getValue(), UTF_8);
      arguments.add(file.toString());
    }

    JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
    OutputStream errors = new java.io.ByteArrayOutputStream();
    int result = compiler.run(null, null, errors, arguments.toArray(String[]::new));
    if (result != 0) {
      throw new IllegalStateException("Can't compile the test sources: " + errors);
    }
  }

  // not java.class.path: under Surefire, it can be a jar whose manifest lists the real classpath
  private static String classpath() {
    return Stream.of(Seed4JModule.class, Nullable.class, StringUtils.class)
      .map(SourceJars::location)
      .collect(Collectors.joining(java.io.File.pathSeparator));
  }

  private static String location(Class<?> type) {
    try {
      return Path.of(type.getProtectionDomain().getCodeSource().getLocation().toURI()).toString();
    } catch (URISyntaxException e) {
      throw new IllegalStateException(e);
    }
  }
}
