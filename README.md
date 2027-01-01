<p align="center">
  <a href="https://seed4j.com">
    <img src="https://raw.githubusercontent.com/seed4j/seed4j-brand/main/brand/logos/seed4j_logo-name.svg" height="300">
  </a>
</p>

# Seed4J

[![Seed4J version](https://img.shields.io/github/v/release/seed4j/seed4j)](https://github.com/seed4j/seed4j/releases)
[![Seed4J Maven Central](https://img.shields.io/maven-central/v/com.seed4j/seed4j-server?color=blue)](https://repo.maven.apache.org/maven2/com/seed4j/seed4j-server/)
[![Seed4J Docker doHub](https://img.shields.io/badge/Docker%20Hub-seed4j%2Fseed4j-blue.svg?style=flat)](https://hub.docker.com/r/seed4j/seed4j)

[![Build Status](https://github.com/seed4j/seed4j/actions/workflows/github-actions.yml/badge.svg?branch=main)](https://github.com/seed4j/seed4j/actions)
[![Coverage](https://sonarcloud.io/api/project_badges/measure?project=seed4j_seed4j&metric=coverage)](https://sonarcloud.io/project/overview?id=seed4j_seed4j)

[![Quality Gate](https://sonarcloud.io/api/project_badges/measure?project=seed4j_seed4j&metric=alert_status)](https://sonarcloud.io/project/overview?id=seed4j_seed4j)
[![Maintainability](https://sonarcloud.io/api/project_badges/measure?project=seed4j_seed4j&metric=sqale_rating)](https://sonarcloud.io/project/overview?id=seed4j_seed4j)

[![Bugs](https://sonarcloud.io/api/project_badges/measure?project=seed4j_seed4j&metric=bugs)](https://sonarcloud.io/project/overview?id=seed4j_seed4j)
[![Vulnerabilities](https://sonarcloud.io/api/project_badges/measure?project=seed4j_seed4j&metric=vulnerabilities)](https://sonarcloud.io/project/overview?id=seed4j_seed4j)
[![Security](https://sonarcloud.io/api/project_badges/measure?project=seed4j_seed4j&metric=security_rating)](https://sonarcloud.io/project/overview?id=seed4j_seed4j)
[![Code Smells](https://sonarcloud.io/api/project_badges/measure?project=seed4j_seed4j&metric=code_smells)](https://sonarcloud.io/project/overview?id=seed4j_seed4j)

## Description

[Seed4J](https://seed4j.com/) is a development platform to quickly generate, develop & deploy modern web applications & microservice architectures.

**Seed4J** will help you to start your project by generating step by step only what you need.

- The generated code uses [Hexagonal Architecture](./documentation/hexagonal-architecture.md)
- The technical code is separated from your business code
- You will only generate the code you want, no additional unused code
- The best quality as possible: 💯% coverage, 0 code smell, no duplication 😎

This is a [sample application](https://github.com/seed4j/seed4j-sample-app) created with Seed4J.

## Designed to be used locally

> [!IMPORTANT]
> Seed4J is designed to run **on your machine**, next to your project: run it locally (see [Quick Start](#quick-start) or [Docker/Podman Quickstart](#dockerpodman-quickstart)).

Seed4J applies the modules directly to a folder of the machine it runs on, and keeps track of them in its `.seed4j/modules` folder. Running it locally lets you:

- generate your project in your own folder, step by step, and only what you need;
- come back later and apply new modules to the same project, as it grows.

The online instance, [start.seed4j.com](https://start.seed4j.com), is only meant to try Seed4J: the projects are generated in a temporary folder of the server, you can only get them back as a zip file, and you can't apply new modules to your existing project with it.

## Quick Start

You need to clone this project and go into the folder:

```bash
git clone https://github.com/seed4j/seed4j
cd seed4j
```

Run the project:

```bash
./mvnw
```

Then, you can navigate to http://localhost:1339 in your browser and [apply your first modules](./documentation/apply-modules.md).

## Some videos

- [What is JHipster Lite and why should you care?](https://youtu.be/RnLGnY-vzLI) by [Julien Dubois](https://twitter.com/juliendubois)
- [Simple WebServices with JHipster Lite](https://youtu.be/mEECPRZjajI) by [Colin Damon](https://www.linkedin.com/in/colin-damon/)
- [JHipster vs JHipster Lite](https://youtu.be/t5GA329FMfU) by [Julien Dubois](https://twitter.com/juliendubois)

## Upgrading an existing generated project

If you have an existing project generated with Seed4J, you can handle breaking changes in latest versions by running the following command:

```bash
mvn -U org.openrewrite.maven:rewrite-maven-plugin:run -Drewrite.recipeArtifactCoordinates=org.openrewrite.recipe:rewrite-spring:RELEASE,com.seed4j:seed4j-server:RELEASE,com.seed4j:seed4j-test:RELEASE -Drewrite.activeRecipes=com.seed4j.UpgradeSeed4J
```

The main interest is for seed4j-extension instances, but it can also be useful if some modules have been renamed: it will update your `.seed4j/modules/history.json` file to use the new module names.

### Upgrading a seed4j-extension to Seed4J 3.0

The recipe moves the types of `seed4j-api` to `com.seed4j.api`, of `seed4j-test` to `com.seed4j.test`, of `seed4j-core-modules` to `com.seed4j.modules` and of `seed4j-server` to `com.seed4j.server`, and replaces `ErrorStatus` by `ErrorCause` and `GeneratorException` by `Seed4JException`. It also replaces:

- the `com.seed4j:seed4j` dependency by `com.seed4j:seed4j-server`, the new coordinate of the server;
- `apply(...)` of the module builder, deprecated since 2.3.0, by `with(...)`;
- the glue of your `CucumberTest`: the REST steps of the server, deprecated since 2.3.0, are removed. Your scenarios now use the steps of `seed4j-test` (`com.seed4j.test.cucumber`), with the same phrases, which apply the modules with the engine instead of the REST API. Unless your own steps use them, `CucumberConfiguration`, `CucumberRestClient` and the `cucumber-spring` and `spring-boot-resttestclient` dependencies are no longer needed: you can delete them. Keep the dependency on the `com.seed4j:seed4j-server` test-jar as long as your tests use its classes: the recipe moves `com.seed4j.UnitTest` to `com.seed4j.server.UnitTest`, use the `UnitTest` of your project instead before deleting it.

Run it before upgrading the Seed4J version of your extension, then fix by hand what it can't migrate:

- an extension is now a library, loaded by seed4j-server (or seed4j-cli) as a module source by its Maven coordinate (see [Java](#java)): replace the `com.seed4j:seed4j-server` dependency by `com.seed4j:seed4j-api` in `provided` scope, then delete the Spring Boot application of your extension (its main class using `Seed4JApp`, its `application.yml` and its `tests-ci` scripts). Test your modules with `seed4j-test`, add `com.seed4j:seed4j-core-modules` in `test` scope when your tests apply modules of seed4j-core-modules;
- the static star imports of a `seed4j-api` type other than `Seed4JModule` (`import static com.seed4j.module.domain.resource.Seed4JModuleRank.*;` for example), and the constants used through `import static com.seed4j.module.domain.Seed4JModule.*;` (`LINE_BREAK`): import them again from `com.seed4j.api`. The same goes for the slugs used through `import static com.seed4j.shared.slug.domain.Seed4JCoreModuleSlug.*;`: import them from `com.seed4j.modules.shared.slug.Seed4JCoreModuleSlug`, in the `toolkit` jar of seed4j-core-modules (`<classifier>toolkit</classifier>`);
- the modules declared as Spring beans (`@Bean Seed4JModuleResource` in a `@Configuration`) are no longer found: return each `Seed4JModuleResource` from a `Seed4JModuleResourceProvider` annotated `@AutoService(Seed4JModuleResourceProvider.class)`, as described in the module creation documentation generated by the `seed4j-extension` module;
- `documentation(...)`, `localEnvironment(...)`, `prerequisites(...)` and `preCommitActions(...)` of the module builder, which write to the `README.md` and `.lintstagedrc.cjs` files generated by seed4j-core-modules, move to its `toolkit` jar: `.documentation(documentationTitle("My doc"), source)` becomes `.with(documentation(documentationTitle("My doc"), source))`, with the static imports of `com.seed4j.modules.shared.readme.ReadmeShortcuts` (`documentation`, `documentationTitle`, `localEnvironment`, `prerequisites`) and `com.seed4j.modules.shared.lintstaged.LintStagedShortcuts` (`preCommitActions`, `stagedFilesFilter`, `preCommitCommands`);
- a `Seed4JException` without an explicit cause is now a technical error, wherever it is thrown: use `userInput(key)` for an invalid input of the user;
- `Seed4JNodePackagesVersionSource` and `JavaDependenciesVersions.merge` are removed: declare the versions of your extension with a `Seed4JDependenciesVersionsProvider`, as the code generated by the `seed4j-extension` module does;
- the other elements of `seed4j-api` deprecated since 2.3.0 are removed. Their replacements in `seed4j-core-modules` (`SpringBootProperties`, `SpringBootLoggers`) are in its `toolkit` jar, without compatibility promise between two versions; or use `seed4j-api`:
  - a `SpringProfile` argument: `springProfile("my-profile")`, `SpringProfile.LOCAL` and `SpringProfile.TEST` become `.profile("my-profile")`, `.profile("local")` and `.profile("test")` on the files below, a blank profile or `SpringProfile.DEFAULT` adds no `.profile(...)`: `springTestProperties(SpringProfile.DEFAULT)` writes to `application` in the test folders, not to `application-test`;
  - `springMainProperties()`: `applicationProperties(ApplicationPropertiesFile.named("application").in("src/main/resources/config/", "src/main/resources/"))`, add `.profile("local")` to this file for `springLocalProperties()` and `.profile("my-profile")` for `springMainProperties(springProfile("my-profile"))`. `springMainBootstrapProperties(...)`: the same with `named("bootstrap")`;
  - `springTestProperties()`: `applicationProperties(ApplicationPropertiesFile.named("application").in("src/test/resources/config/", "src/test/resources/").profile("test"))`, `.profile("my-profile")` instead of `.profile("test")` for `springTestProperties(springProfile("my-profile"))`. `springTestBootstrapProperties()`: `named("bootstrap")` in the same folders, without profile;
  - `springMainLogger(name, level)` and `springTestLogger(name, level)`: `with(builder -> builder.optionalReplacements().in(path("src/main/resources/logback-spring.xml")).add(lineBeforeText("<!-- seed4j-needle-logback-add-log -->"), builder.indentation().spaces() + "<logger name=\"my.logger\" level=\"WARN\" />"))`, with `src/test/resources/logback.xml` for the test logger;
  - `Seed4JModuleOrganization.SPRINGBOOT_DEPENDENCY`: `Seed4JModuleOrganization.builder().addDependency("spring-boot").build()`;
- `integrationTestExtension(extensionClass)` of the module builder, specific to Spring Boot, is removed: add the two mandatory replacements yourself: `mandatoryReplacements().in(path("src/test/java").append(properties.packagePath()).append("IntegrationTest.java")).add(lineBeforeText("import org.springframework.boot.test.context.SpringBootTest;"), "import org.junit.jupiter.api.extension.ExtendWith;").add(lineBeforeText("public @interface"), "@ExtendWith(MyExtension.class)")`.

## Prerequisites

### Java

You need to have Java 25:

- [JDK 25](https://openjdk.java.net/projects/jdk/25/)
- If [SDKMAN](https://sdkman.io/) is installed you can run `sdk env` at project root.

### Node.js and NPM

- [Node.js](https://nodejs.org/): we use Node to run a development web server and build the project. Depending on your system, you can install Node either from source or as a pre-packaged bundle.

After installing Node, you should be able to run the following command to install development tools.

```bash
npm ci
```

You will only need to run this command when dependencies change in [package.json](package.json).

```bash
npm install
```

## Test the project

To launch tests:

```bash
./mvnw clean test
```

To launch tests and integration tests:

```bash
./mvnw clean verify
```

## GraalVM Native Support

This project has been configured to let you generate either a lightweight container or a native executable. It is also possible to run your tests in a native image.

A native image can't load classes at runtime: it contains the modules of `seed4j-core-modules` and ignores the
`seed4j.sources` property, so it can't use extensions. Use the JVM jar or Docker image to add extensions.
Lightweight Container with Cloud Native Buildpacks

If you're already familiar with Spring Boot container images support, this is the easiest way to get started.
Docker should be installed and configured on your machine prior to creating the image.

To create the image, run the following goal:

```bash
./mvnw -pl seed4j-server spring-boot:build-image -Pnative
```

Then, you can run the app like any other container:

```bash
docker run -p 1339:1339 --rm docker.io/library/seed4j:<VERSION>
```

## Executable with Native Build Tools

Use this option if you want to explore more options such as running your tests in a native image.
The GraalVM native-image compiler should be installed and configured on your machine.

NOTE: GraalVM for JDK 25+ is required.

To create the executable, run the following goal:

```bash
./mvnw -pl seed4j-server native:compile -Pnative -DskipTests
```

Then, you can run the app as follows:

```bash
./seed4j-server/target/seed4j
```

You can also run your existing tests suite in a native image. This is an efficient way to validate the compatibility of your application.

To run your existing tests in a native image, run the following goal:

```bash
./mvnw -pl seed4j-server test -PnativeTest
```

## Lint

We use multiple linters check and lint your code:

- [Oxlint](https://oxc.rs/docs/guide/usage/linter.html) for JavaScript/TypeScript
- [Prettier](https://github.com/prettier/prettier) for the format
  - [prettier-java](https://github.com/jhipster/prettier-java) for Java
- [Stylelint](https://stylelint.io/) for style
  - [stylelint-scss](https://github.com/stylelint-scss) for SCSS

To check:

```bash
npm run lint:ci
```

To lint and fix all code:

```bash
npm run lint
```

## Sonar Analysis

To launch local Sonar Analysis:

```bash
docker compose -f seed4j-server/src/main/docker/sonar.yml up -d
```

You need to wait for Sonar to be up before getting the Sonar token:

```bash
docker logs -f sonar-token && SONAR_TOKEN=$(docker logs sonar-token)
```

Then:

```bash
./mvnw clean verify sonar:sonar -Dsonar.token=$SONAR_TOKEN
```

You can use a single command:

```bash
docker compose -f seed4j-server/src/main/docker/sonar.yml up -d \
  && docker logs -f sonar-token && SONAR_TOKEN=$(docker logs sonar-token) \
  && ./mvnw clean verify sonar:sonar -Dsonar.token=$SONAR_TOKEN
```

So you can check the result at http://localhost:9001

## Run the project

You can run the project using Maven, as `spring-boot:run` is the default target:

```bash
./mvnw
```

It uses the modules of `seed4j-core-modules` compiled in the project (`seed4j-core-modules/target/classes`), with the
`dev` Spring profile (the modules of the classpath instead of the configured module sources).

To run `Seed4JApp` from your IDE, activate the `dev` Maven profile: it puts `seed4j-core-modules` on the classpath and
includes the `dev` Spring profile (in `application.yml`, filtered by Maven).

To run a jar of your local build with its modules:

```bash
./mvnw package -Pdev
java -jar seed4j-server/target/*-exec.jar
```

The jar of a build without the `dev` profile (`./mvnw install`, or a released jar) doesn't contain the modules: it
resolves their sources from the Maven repositories at startup, by default
`com.seed4j:seed4j-core-modules` at the version of Seed4J (installed in `~/.m2` by `./mvnw install`, from Maven Central for a
released version). The resolution is cached: the following starts do no Maven work. The sources are set in the
`seed4j.sources` property, in this order, each one by its Maven coordinate or by a local path:

```yaml
seed4j:
  sources:
    - coordinate: com.seed4j:seed4j-core-modules:3.0.0
    - coordinate: com.example:my-extension:1.2.0
    - path: /opt/seed4j/other-extension.jar
      dependencies:
        - /opt/seed4j/other-extension-library.jar
  sources-resolution: # all optional, absolute paths
    settings: /home/me/.m2/settings.xml # repositories, mirrors, proxies, credentials; default ~/.m2/settings.xml
    local-repository: /home/me/.m2/repository # default: the one of the settings, else ~/.m2/repository
    offline: false
    cache-folder: /home/me/.cache/seed4j # default ~/.cache/seed4j
    snapshots-refresh: 1d # how long a resolved -SNAPSHOT is kept before looking for a newer one
```

So you can navigate to http://localhost:1339 in your browser.

These following profiles are available, and you can use it to only display the frameworks you want:

- angular
- react
- vue

For example, you can run:

```bash
./mvnw -Dspring-boot.run.profiles=vue
```

or

```bash
java -jar seed4j-server/target/*.jar --spring.profiles.active=vue
```

## Docker/Podman Quickstart

To start a local instance of Seed4J, go to your desired application folder and run:

```bash
docker run --rm --pull=always -p 1339:1339 -v $(pwd):/tmp/seed4j/:Z -it seed4j/seed4j:latest
```

Or with podman:

```bash
podman run --rm --pull=always -p 1339:1339 -v $(pwd):/tmp/seed4j/:Z -u root -it seed4j/seed4j:latest
```

Then, go to [http://localhost:1339](http://localhost:1339)

The image contains `seed4j-core-modules` in its local Maven repository (`/code/repository`): with the default module
sources, it starts without network.

To add extensions, set the module sources with environment variables. A list given by the environment replaces the whole
default list, so declare `seed4j-core-modules` too:

```yaml
services:
  seed4j:
    image: seed4j/seed4j:3.0.0
    ports:
      - 1339:1339
    environment:
      SEED4J_SOURCES_0_COORDINATE: com.seed4j:seed4j-core-modules:3.0.0
      SEED4J_SOURCES_1_COORDINATE: com.example:my-extension:1.2.0
    volumes:
      - .:/tmp/seed4j
      - seed4j-repository:/code/repository
      - seed4j-cache:/home/seed4j/.cache/seed4j
volumes:
  seed4j-repository:
  seed4j-cache:
```

A source missing from the repository of the image is downloaded at the first start, from Maven Central (or from the
repositories of a `settings.xml` mounted in the container and set with `SEED4J_SOURCESRESOLUTION_SETTINGS`). With the
`seed4j-repository` volume, it is downloaded once; with the `seed4j-cache` volume, the following starts reuse the
resolution without any Maven work. The other options of `seed4j.sources-resolution` are set the same way, for example
`SEED4J_SOURCESRESOLUTION_OFFLINE: 'true'`.

Docker fills a named volume with the content of the image only when the volume is empty: when you change the image
version, change the `seed4j-core-modules` coordinate to the same version and recreate the `seed4j-repository` volume
(`docker compose down --volumes`), or the new version is downloaded at the first start.

## e2e tests

You need to run the project first and to install the Playwright browser once (`npm run test:install-browser --workspace seed4j-server`). Then, you can run the end-to-end tests:

```bash
npm run e2e --workspace seed4j-server
```

Or in headless mode:

```bash
npm run e2e:headless --workspace seed4j-server
```

## Generate your project

Once started, go to http://localhost:1339, select your option and generate the code you want, step by step, and only what you need.

See [Applying modules](./documentation/apply-modules.md) for a complete guide: first project, adding modules to an existing project, REST API and troubleshooting.

## Contributing

We are honored by any contributions you may have small or large. Please refer to our [contribution guidelines and instructions document](https://github.com/seed4j/seed4j/blob/main/CONTRIBUTING.md) for any information about contributing to the project.

## Fork

This project is a fork of the original [JHipster Lite](https://github.com/jhipster/jhipster-lite), now maintained under the **Seed4J** organization. It will be developed and maintained by the original authors of JHipster Lite project.
