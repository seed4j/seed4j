# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What This Project Is

**Seed4J** is a code-generation platform (fork of JHipster Lite). It runs as a Spring Boot web app (port 1339) and exposes a Vue 3 UI + REST API that lets users apply "modules" to generate starter code for their own projects. The generated code follows hexagonal architecture.

## Repository Layout

Maven reactor (`pom.xml` at the root is `seed4j-parent`) and npm workspaces (root `package.json`):

- `seed4j-api/`: what a module is made of (`Seed4JModule` and its building blocks, error utilities), the
  only dependency of the official modules and the extensions. Plain Java, without Spring.
- `seed4j-engine/`: the engine applying modules to projects and keeping the history of the generated projects, without
  Spring, split by function rather than by hexagonal layers: `com.seed4j.engine` (the engine, its builder and the types of
  its API) and `com.seed4j.engine.{catalog,apply,properties,javabuild,nodejs,git,source,history,preset,shared}`.
  `com.seed4j.engine.Seed4JEngine.create()` (or its builder) gives an engine: see `seed4j-engine/README.md`.
- `seed4j-test/`: test tools for modules (`com.seed4j.test`: `assertThatModule`, `propertiesBuilder`,
  `FakeSeed4JModuleServices`; Cucumber steps in `com.seed4j.test.cucumber`), the test dependency of the official modules
  and the extensions.
- `seed4j-core-modules/`: the official modules (`com.seed4j.generator`, slugs) and their templates and dependency versions.
- `seed4j-server/`: the Seed4J application (REST API, Vue frontend, projects, statistics), published as `com.seed4j:seed4j`.

Each module runs its own tests: the api code is tested by the engine tests (the api only tests its OpenRewrite
recipes, in `seed4j-api/src/main/resources/META-INF/rewrite`, migrating the extensions), which are autonomous (frozen copies of the official
templates and catalogs they need, in `seed4j-engine/src/test/resources`). The coverage is global: `seed4j-server` checks 100%
coverage of all the modules (except `seed4j-test`) with the execution data of every module.

- Root: global tooling shared by all modules (Prettier, lint-staged/husky, Checkstyle, Renovate).

Commands below are run from the root.

## Commands

### Run the application

```bash
./mvnw
# Then navigate to http://localhost:1339
```

### Test

```bash
./mvnw clean test   # unit tests only
./mvnw clean verify # unit + integration tests (full suite)

# Single test class
./mvnw -Dtest=MyClassTest test

# Single test method
./mvnw -Dtest=MyClassTest#shouldDoSomething test
```

### Frontend

```bash
npm ci                                  # install dependencies (after package.json changes)
npm run build --workspace seed4j-server # build frontend assets
npm run lint:ci                         # check JS/TS/SCSS formatting (no fixes)
npm run lint                            # auto-fix JS/TS/SCSS
```

### Lint (Java + Frontend)

```bash
npm run lint:ci # Oxlint + typecheck (app and tests) + Prettier check
npm run lint    # Oxlint + Prettier + Stylelint with auto-fix
```

Prettier also formats Java via `prettier-java`. Java style is additionally enforced by Checkstyle (runs as part of `mvn verify`).

### Sonar (local)

```bash
docker compose -f seed4j-server/src/main/docker/sonar.yml up -d
docker logs -f sonar-token && SONAR_TOKEN=$(docker logs sonar-token)
./mvnw clean verify sonar:sonar -Dsonar.token=$SONAR_TOKEN
```

## Architecture

### Hexagonal Architecture (Application Service Flavor)

Every bounded context of `seed4j-server` in `com.seed4j` follows this package structure (`seed4j-engine` is split by function, see Repository Layout):

```
my_context/
  domain/           # Business logic — no framework dependencies; ports (interfaces) live here
  application/      # Orchestration only: get → operate → save/dispatch; transactions; auth checks
  infrastructure/
    primary/        # Inbound adapters (REST controllers, Spring @Configuration beans)
    secondary/      # Outbound adapters implementing domain ports (persistence, external APIs)
```

**Rule:** `domain` depends on nothing. `application` depends on `domain`. `infrastructure` depends on both but not the other way around.

### Top-Level Bounded Contexts (`com.seed4j`)

| Package      | Responsibility                                                                                                                                                                      |
| ------------ | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `generator/` | One sub-package per technology module (e.g. `springboot`, `vue`, `angular`), in `seed4j-core-modules`: a factory and a resource provider, without Spring (see Module System below). |
| `module/`    | Module management exposed by the server (REST API, landscape), applying the modules with the engine.                                                                                |
| `project/`   | Generated-project download and history exposure (server), reading the history through the engine.                                                                                   |
| `shared/`    | Cross-cutting value types and utilities (`error`, `slug`, `collection`, etc.).                                                                                                      |
| `statistic/` | Analytics/statistics tracking.                                                                                                                                                      |
| `wire/`      | Spring wiring for frontend, security, springdoc, git info.                                                                                                                          |

### Module System (how to add a new generator module)

A module is a single package of `seed4j-core-modules`, `com.seed4j.generator.my_module`, without Spring:

1. **Slug**: add the module slug to the `Seed4JCoreModuleSlug` enum (`com.seed4j.shared.slug.domain`).

2. **Factory**: package-private class `MyModuleFactory` with `buildModule(Seed4JModuleProperties)` returning `Seed4JModule`
   (its constructor takes `Seed4JModuleServices` when it needs the engine services).
   - Templates go in `seed4j-core-modules/src/main/resources/generator/my-module/` as `*.mustache` files.
   - Start with `Seed4JModulesAssertions.assertThatModule(module).hasPrefixedFiles(...)` (from `seed4j-test`) in a `@UnitTest`.

3. **Resource provider**: class `MyModuleResource` implementing `Seed4JModuleResourceProvider`, annotated
   `@AutoService(Seed4JModuleResourceProvider.class)`: it returns the `Seed4JModuleResource` built with the fluent builder
   (slug, properties definition, API doc, organization, tags, factory). The engine discovers it with `ServiceLoader`.
   - `CoreModulesArchTest` checks that a module does not depend on another module (only on the code shared by modules) and
     that its factory is not public.

4. **Cucumber integration test** in `seed4j-core-modules/src/test/features/my-module.feature` (steps provided by `seed4j-test`, package
   `com.seed4j.test.cucumber`):
   - One scenario asserting that the module produces a key file (not a duplicate of the unit test).

5. **Dependencies** for the generated project:
   - Java deps → `seed4j-core-modules/src/main/resources/generator/dependencies/pom.xml`
   - NPM deps → `seed4j-core-modules/src/main/resources/generator/dependencies/common/package.json` (or framework-specific folder)
   - Docker images → `seed4j-core-modules/src/main/resources/generator/dependencies/Dockerfile`
   - These files are declared by `Seed4JCoreDependenciesVersions` (`com.seed4j.shared.dependencies`), a
     `Seed4JDependenciesVersionsProvider`: a new npm framework folder is a new `Seed4JNodePackagesVersionSource` value.
     The engine reads the versions files declared by each module source (seed4j-core-modules, extensions): a module
     uses the versions of its own source first. `EngineResourcesPathsTest` keeps seed4j-core-modules paths out of the
     engine.

6. **CI integration**: add the module to `tests-ci/generate.sh` and `.github/workflows/github-actions.yml`.

### Frontend (`seed4j-server/src/main/webapp/`)

Vue 3 + TypeScript, built with Vite. Unit tests use Vitest; E2E/component tests use Playwright (`npm run test:install-browser --workspace seed4j-server` installs its browser).

```bash
npm run test:unit:coverage --workspace seed4j-server # Vitest with coverage
npm run e2e:headless --workspace seed4j-server       # Playwright E2E headless
npm run dev:tikui --workspace seed4j-server          # Pattern library at http://localhost:9005
```

### Test Annotations

- `@UnitTest` — marks pure unit tests (no Spring context).
- `@IntegrationTest` — marks tests that spin up a Spring context.
- Cucumber tests run via `CucumberTest`: the modules scenarios live in `seed4j-core-modules/src/test/features/` and apply the modules
  with the engine, the server scenarios live in `seed4j-server/src/test/features/` and go through the REST API.

## Key Conventions

- **Types Driven Development**: create dedicated value types for each business concept (e.g. `Firstname`, not `String`). Compilation catches mis-ordering of parameters.
- **No business logic in `application`**: it only orchestrates; all rules belong in `domain`.
- **100% coverage expected** — the project targets zero code smells and no coverage gaps.
- **Dependency versions for generated code** are managed centrally under `seed4j-core-modules/src/main/resources/generator/dependencies/` and updated automatically by Renovate/Dependabot — do not hardcode versions in module templates.
