package com.seed4j.modules.client.svelte.core;

import static com.seed4j.api.Seed4JModule.*;
import static com.seed4j.modules.shared.dependencies.Seed4JNodePackagesVersionSource.COMMON;
import static com.seed4j.modules.shared.dependencies.Seed4JNodePackagesVersionSource.SVELTE;
import static com.seed4j.modules.shared.lintstaged.LintStagedShortcuts.preCommitActions;
import static com.seed4j.modules.shared.lintstaged.LintStagedShortcuts.preCommitCommands;
import static com.seed4j.modules.shared.lintstaged.LintStagedShortcuts.stagedFilesFilter;
import static com.seed4j.modules.shared.readme.ReadmeShortcuts.documentation;
import static com.seed4j.modules.shared.readme.ReadmeShortcuts.documentationTitle;
import static com.seed4j.modules.typescript.common.VitestShortcuts.vitestCoverageExclusion;

import com.seed4j.api.Seed4JModule;
import com.seed4j.api.error.Assert;
import com.seed4j.api.file.Seed4JDestination;
import com.seed4j.api.file.Seed4JSource;
import com.seed4j.api.nodejs.NodeLazyPackagesInstaller;
import com.seed4j.api.properties.Seed4JModuleProperties;
import com.seed4j.api.replacement.RegexNeedleAfterReplacer;
import com.seed4j.api.resource.Seed4JModuleServices;
import java.util.function.Consumer;

class SvelteModuleFactory {

  private static final Seed4JSource SOURCE = from("client/svelte");
  private static final Seed4JSource WEBAPP_SOURCE = SOURCE.append("src/main/webapp");
  private static final Seed4JDestination WEBAPP_DESTINATION = to("src/main/webapp");
  private static final RegexNeedleAfterReplacer VITEST_CONFIG_IMPORT = lineAfterRegex("from 'vitest/config';");

  private final NodeLazyPackagesInstaller nodeLazyPackagesInstaller;

  SvelteModuleFactory(Seed4JModuleServices services) {
    this.nodeLazyPackagesInstaller = services.nodeLazyPackagesInstaller();
  }

  Seed4JModule buildModule(Seed4JModuleProperties properties) {
    Assert.notNull("properties", properties);

    // @formatter:off
    return moduleBuilder(properties)
      .with(preCommitActions(stagedFilesFilter("{src/**/,}*.{ts,svelte}"), preCommitCommands("eslint --fix", "prettier --write")))
      .with(documentation(documentationTitle("Svelte"), SOURCE.file("documentation/svelte.md")))
      .gitIgnore()
        .comment("Svelte")
        .pattern(".svelte-kit/")
        .and()
      .packageJson()
        .removeDevDependency(packageName("@tsconfig/recommended"))
        .addDevDependency(packageName("svelte"), SVELTE)
        .addDevDependency(packageName("@sveltejs/adapter-static"), SVELTE)
        .addDevDependency(packageName("@sveltejs/kit"), SVELTE)
        .addDevDependency(packageName("@sveltejs/vite-plugin-svelte"), SVELTE)
        .addDevDependency(packageName("@testing-library/svelte"), SVELTE)
        .addDevDependency(packageName("eslint-plugin-svelte"), SVELTE)
        .addDevDependency(packageName("prettier-plugin-svelte"), SVELTE)
        .addDevDependency(packageName("svelte-check"), SVELTE)
        .addDevDependency(packageName("jsdom"), COMMON)
        .addDevDependency(packageName("vite"), COMMON)
        .addScript(scriptKey("build"), scriptCommand("npm-run-all build:*"))
        .addScript(scriptKey("build:svelte-check"), scriptCommand("svelte-kit sync && svelte-check --tsconfig ./tsconfig.json"))
        .addScript(scriptKey("build:vite"), scriptCommand("vite build"))
        .addScript(scriptKey("dev"), scriptCommand("npm-run-all --parallel dev:*"))
        .addScript(scriptKey("dev:vite"), scriptCommand("vite dev"))
        .addScript(scriptKey("prepare"), scriptCommand("svelte-kit sync && husky"))
        .addScript(scriptKey("preview"), scriptCommand("vite preview"))
        .addScript(scriptKey("start"), scriptCommand("vite dev"))
        .addScript(scriptKey("watch:tsc"), scriptCommand("svelte-check --tsconfig ./tsconfig.json --watch"))
        .and()
      .postActions()
        .add(context -> nodeLazyPackagesInstaller.runInstallIn(context.projectFolder(), properties.nodePackageManager()))
        .and()
      .files()
        .batch(SOURCE, to("."))
          .addTemplate("vite.config.ts")
          .and()
        .batch(WEBAPP_SOURCE, WEBAPP_DESTINATION)
          .addTemplate("app.html")
          .addTemplate("routes/+layout.ts")
          .addTemplate("routes/+page.svelte")
          .addTemplate("app/home/infrastructure/primary/HomepageSvelte.svelte")
          .and()
        .batch(WEBAPP_SOURCE.append("content/images"), WEBAPP_DESTINATION.append("content/images"))
          .addFile("svelte-logo.png")
          .addFile("seed4j_logo-name.png")
          .and()
        .add(SOURCE.template("src/test/webapp/unit/home/infrastructure/primary/HomepageSvelte.spec.ts"), to("src/test/webapp/unit/home/infrastructure/primary/HomepageSvelte.spec.ts"))
        .and()
      .with(patchEslintConfig(properties))
      .with(patchTsConfig())
      .with(patchVitestConfig(properties))
      .with(patchPrettierConfig())
      .build();
    // @formatter:on
  }

  private Consumer<Seed4JModuleBuilder> patchEslintConfig(Seed4JModuleProperties properties) {
    String sveltePluginConfig = """
    \t...svelte.configs.recommended,
    \t{
    \t\tfiles: ['**/*.svelte', '**/*.svelte.ts'],
    \t\tlanguageOptions: {
    \t\t\tparserOptions: { parser: typescript.parser },
    \t\t\tglobals: { ...globals.browser },
    \t\t},
    \t},\
    """.replace("\t", properties.indentation().spaces());
    // @formatter:off
    return moduleBuilder -> moduleBuilder
      .mandatoryReplacements()
        .in(path("eslint.config.js"))
          .add(lineAfterRegex("from '@eslint/js'"), "import svelte from 'eslint-plugin-svelte';")
          .add(lineAfterRegex("...typescript.configs.recommended"), sveltePluginConfig)
          .add(text("files: ['**/*.ts']"), "files: ['**/*.ts', '**/*.svelte']")
          .add(text("ignores: ["), "ignores: ['.svelte-kit/', ")
          .and()
        .and();
    // @formatter:on
  }

  private Consumer<Seed4JModuleBuilder> patchTsConfig() {
    // @formatter:off
    return moduleBuilder -> moduleBuilder
      .mandatoryReplacements()
        .in(path("tsconfig.json"))
          .add(text("@tsconfig/recommended/tsconfig.json"), "$app/tsconfig")
          .add(text("\"types\": ["), "\"types\": [\"$app/types\", \"vite/client\", ")
          .and()
        .and();
    // @formatter:on
  }

  private Consumer<Seed4JModuleBuilder> patchVitestConfig(Seed4JModuleProperties properties) {
    // @formatter:off
    return moduleBuilder -> moduleBuilder
      .mandatoryReplacements()
        .in(path("vitest.config.ts"))
          .add(VITEST_CONFIG_IMPORT, "import { svelteKitConfig, webappAlias } from './vite.config.ts';")
          .add(VITEST_CONFIG_IMPORT, "import { svelteTesting } from '@testing-library/svelte/vite';")
          .add(VITEST_CONFIG_IMPORT, "import { sveltekit } from '@sveltejs/kit/vite';")
          .add(lineBeforeText("resolve: {"), properties.indentation().spaces() + "plugins: [sveltekit(svelteKitConfig), svelteTesting()],")
          .add(text("tsconfigPaths: true,"), "alias: webappAlias,")
          .add(text("environment: 'node',"), "environment: 'jsdom',")
          .add(text("'src/main/webapp/**/*.ts?(x)'"), "'src/main/webapp/**/*.ts?(x)', 'src/main/webapp/**/*.svelte'")
          .and()
        .and()
      .with(vitestCoverageExclusion("src/main/webapp/routes/**"));
    // @formatter:on
  }

  private Consumer<Seed4JModuleBuilder> patchPrettierConfig() {
    // @formatter:off
    return moduleBuilder -> moduleBuilder
      .mandatoryReplacements()
        .in(path(".prettierrc"))
          .add(lineAfterText("plugins:"), "  - prettier-plugin-svelte")
          .and()
        .and();
    // @formatter:on
  }
}
