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

Starting the engine with `seed4j-core-modules` and listing its modules takes about 360 ms in a new JVM (classes loading
included, without AOT cache) and under 100 ms for the next starts in the same JVM (target: 500 ms).
`EngineStartupTest`, in `seed4j-server`, measures it and logs the durations. The resolution of the module sources
declared by Maven coordinates is not included: it is cached in `sources-resolution.json` (see [Module sources](#module-sources)).

## Module sources

The engine finds the modules with `ServiceLoader`: each jar of the classpath declaring a `Seed4JModuleResourceProvider`
or a `Seed4JDependenciesVersionsProvider` (seed4j-core-modules, an extension) is a module source. Both are declared with
`@AutoService`. The folders of the classpath (the project under development: its main and test classes and resources,
in one or several folders depending on the build tool) together make one source.

A module uses the versions and the templates of its own source first, then those of the other sources: an extension can
use another version than seed4j-core-modules for its own modules, without changing the modules of seed4j-core-modules.
A slug provided by two sources stops the engine. The templates of a given source are read in its jar or folder, then in
the jars or folders of its dependencies, in their order: an extension can use the templates of a library it embeds (the
`toolkit` jar of seed4j-core-modules, for example), or override them with its own copy.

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

A source can also be declared by its Maven coordinate: the engine resolves its jar and its runtime dependencies (without
seed4j-api) from the Maven repositories, and keeps the declared order between path and coordinate sources:

```java
Seed4JEngine engine = Seed4JEngine.builder()
  .sources(
    List.of(
      Seed4JDeclaredSource.coordinate("com.seed4j:seed4j-core-modules:3.0.0"),
      Seed4JDeclaredSource.coordinate("com.example:my-extension:1.2.0")
    )
  )
  .build();
```

A coordinate can also be an aggregator, a pom with `pom` packaging: the engine loads each of its dependencies (of scope
compile or runtime, not optional, in their order) as a source of its own, as if they were declared one by one in its
place, and expands the aggregators among them too. So `com.seed4j:seed4j-core-modules` can group several sources. A
source reached twice through aggregators, or declared and reached through an aggregator, is loaded once, at its first
place; an aggregator without any source, or a coordinate declared twice, stops the engine. A relocated coordinate is
never an aggregator: the engine loads the coordinate it is relocated to.

By default, the resolution uses the Maven settings of the user (`~/.m2/settings.xml`) and the local repository they
declare (`~/.m2/repository` if none), online: the repositories, mirrors, proxies and credentials of the settings apply.
Change them with `sourcesResolution(...)`:

```java
Seed4JEngine engine = Seed4JEngine.builder()
  .sources(List.of(Seed4JDeclaredSource.coordinate("com.example:my-extension:1.2.0")))
  .sourcesResolution(Seed4JSourcesResolution.defaults().offline(true).cacheFolder(Path.of("/var/cache/seed4j")))
  .build();
```

The resolution is kept in `sources-resolution.json` of the cache folder (`~/.cache/seed4j` by default): a start with the
same coordinates and options reads it and does no Maven work, until a jar of the cache disappears. A resolution with a
snapshot coordinate (`-SNAPSHOT`) is done again after the snapshots refresh delay (one day by default, as Maven does,
`snapshotsRefresh(...)` to change it): delete the cache folder to get a just published snapshot.

A source is built with a version of seed4j-api: the engine runs it if the application provides seed4j-api with the same
major version and the same or a later minor version (the patch version doesn't matter): an extension built with
seed4j-api 3.1 runs with seed4j-api 3.1 or 3.4, not 3.0 nor 4.0. A coordinate that can't be resolved (its error names
the repositories used), a source not depending on seed4j-api or depending on a seed4j-api the application can't run
stops the engine. `Seed4JEngine.apiVersion()` gives the seed4j-api version of the application (to display it, for
example), without an engine.

Every one of these failures, like a module provided by two sources or depending on a module no source provides, is a
`Seed4JSourceException` (and so is an invalid coordinate given to `Seed4JDeclaredSource.coordinate`): its message names
the source and the reason, for the person who declared the sources. Any other exception of the engine is a bug.

### Outdated sources

`Seed4JSourceVersions.read(sources, resolution)` gives one entry per declared source, in their declaration order. For a
source declared by coordinate (`MavenSourceVersions`): its declared version, the latest published version and the latest
version the application can run (same seed4j-api rule as above; for an aggregator, the latest version whose sources all
follow it); a source declared by path has no versions
(`LocalSourceVersions`). It needs no engine: the sources aren't loaded.

```java
for (Seed4JSourceVersions versions : Seed4JSourceVersions.read(sources, Seed4JSourcesResolution.defaults())) {
  switch (versions) {
    case MavenSourceVersions maven when maven.outdated() -> System.out.println(
      maven.source() + " can be updated to " + maven.latestCompatible()
    );
    case MavenSourceVersions maven -> System.out.println(maven.source() + " is up to date");
    case LocalSourceVersions local -> System.out.println(local.source() + " is a local source");
  }
}
```

It reads the repositories of the given resolution at each call, their versions just published included (no cache). It
fails when a repository can't be reached (its error names the repositories used) or the declared version isn't a valid
version (a `Seed4JSourceException`); it gives the declared version when nothing newer is published, and offline.
Snapshots are never proposed, nor pre-releases (a version with a qualifier, like `1.2.0-RC1`) for a declared
release. A newer version the application can't use (needing a later seed4j-api, or with an unreadable pom, skipped and
logged) is never proposed: `newerIncompatible()` tells it exists. It changes nothing: the application updates its own
sources configuration.

## Apply modules

```java
// true: commit each applied module in the project git repository
Seed4JModuleProperties properties = new Seed4JModuleProperties(projectFolder, true, Map.of("baseName", "myapp"));

engine.apply(new Seed4JModulesToApply(List.of(new Seed4JModuleSlug("init"), new Seed4JModuleSlug("maven-java")), properties));
```

It also gives the available modules (`modules()`), the graph of their dependencies (`graph()`, in the order they apply) and the presets (`presets()`).

The modules applied to a project are recorded in its `.seed4j/modules` folder: `history(projectFolder)` reads them back. Each
recorded action keeps the source that provided the module (`ProjectAction.source()`): its coordinate
(`groupId:artifactId:version`) or its path; the actions recorded before give `Seed4JModuleSourceId.UNKNOWN`.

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

## Logging

The engine logs with the SLF4J API, and so does the Maven resolver it uses for the sources declared by coordinate, under
`org.eclipse.aether` and `eu.maveniverse.maven.mima`. At the `INFO` level, the resolver tells, for example, that it
loaded the list of the group prefixes a repository provides (it uses it to avoid asking Maven Central for an artifact it
can't have). An application writing its own output on the console, like a command line tool, can set these loggers to
`WARN`.

## Native image

The engine jar ships its GraalVM metadata (`META-INF/native-image`): a native application needs no configuration for it.
