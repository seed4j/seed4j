# seed4j-engine

The engine applying Seed4J modules to projects. Use it to build your own Seed4J application, such as a command line.

## Dependencies

```xml
<dependency>
  <groupId>com.seed4j</groupId>
  <artifactId>seed4j-engine</artifactId>
  <version>${seed4j.version}</version>
</dependency>
<dependency>
  <!-- the official modules, add the extensions you want to use next to it -->
  <groupId>com.seed4j</groupId>
  <artifactId>seed4j-core-modules</artifactId>
  <version>${seed4j.version}</version>
</dependency>
```

The engine logs with the SLF4J API: the application provides the implementation (Logback, `slf4j-simple`...), without
it the logs are dropped.

## Start the engine

The engine is a plain Java object, without framework: create it once and keep it.

```java
Seed4JEngine engine = Seed4JEngine.create();
```

The application needs at least one module: the official modules, or an extension.

## Module sources

The engine finds the modules with `ServiceLoader`: each jar of the classpath declaring a `Seed4JModuleResourceProvider`
or a `Seed4JDependenciesVersionsProvider` (seed4j-core-modules, an extension) is a module source. Both are declared with
`@AutoService`. The folders of the classpath (the project under development: its main and test classes and resources,
in one or several folders depending on the build tool) together make one source.

A module uses the versions and the templates of its own source first, then those of the other sources: an extension can
use another version than seed4j-core-modules for its own modules, without changing the modules of seed4j-core-modules.
A slug provided by two sources stops the engine.

The sources can also be given instead of the classpath ones, each one with the jars or folders of its dependencies
(without seed4j-api, which the engine provides):

```java
Seed4JEngine engine = Seed4JEngine.builder()
  .sources(
    List.of(
      Seed4JDeclaredSource.path(Path.of("seed4j-core-modules.jar"), List.of()),
      Seed4JDeclaredSource.path(Path.of("my-extension.jar"), List.of(Path.of("my-library.jar")))
    )
  )
  .build();
```

Each source gets its own class loader, sharing only the JDK, seed4j-api and the SLF4J API with the engine: two sources
can use different versions of a same library. A source only provides the modules and dependencies versions declared in
its own jar or folder, not the ones of its dependencies. After its own source, a module reads the other sources in the
given order. A path that does not exist, a source declared twice, a provider that can't be loaded, or a source
declaring no module nor dependencies versions stops the engine. The engine keeps the jars of these sources open: close it
(`Seed4JEngine` is `AutoCloseable`) when it is not used anymore.

## Apply modules

```java
// true: commit each applied module in the project git repository
Seed4JModuleProperties properties = new Seed4JModuleProperties(projectFolder, true, Map.of("baseName", "myapp"));

engine.apply(new Seed4JModulesToApply(List.of(new Seed4JModuleSlug("init"), new Seed4JModuleSlug("maven-java")), properties));
```

It also gives the available modules (`modules()`), the graph of their dependencies (`graph()`, in the order they apply) and the presets (`presets()`).

The modules applied to a project are recorded in its `.seed4j/modules` folder: `history(projectFolder)` reads them back.

## Configuration

`Seed4JEngine.builder()` changes some parts of the engine; `Seed4JEngine.create()` is `Seed4JEngine.builder().build()`.

```java
Seed4JEngine engine = Seed4JEngine.builder()
  .hiddenModules(new Seed4JHiddenModules(List.of("angular-core"), List.of("client")))
  .eventsListener(moduleApplied -> statistics.add(moduleApplied))
  .presetFolder("my-presets")
  .build();
```

| Method           | Description                                                            | Default      |
| ---------------- | ---------------------------------------------------------------------- | ------------ |
| `hiddenModules`  | Modules to hide, by slug or by tag (and the modules depending on them) | none         |
| `eventsListener` | Receives each applied module (`Seed4JModuleApplied`)                   | does nothing |
| `presetFolder`   | Classpath folder of the presets (`*.json` files)                       | `presets`    |

The other methods replace parts of the engine, in tests: `modules` gives the modules to apply instead of the ones of the classpath sources (their files and dependencies versions still come from these sources), `presets` gives the presets.

## Native image

The engine jar ships its GraalVM metadata (`META-INF/native-image`): a native application needs no configuration for it.
