package com.seed4j.modules.client.vue.core;

import static com.seed4j.api.Seed4JModule.*;
import static com.seed4j.modules.shared.dependencies.Seed4JNodePackagesVersionSource.COMMON;
import static com.seed4j.modules.shared.dependencies.Seed4JNodePackagesVersionSource.VUE;
import static com.seed4j.modules.shared.lintstaged.LintStagedShortcuts.preCommitActions;
import static com.seed4j.modules.shared.lintstaged.LintStagedShortcuts.preCommitCommands;
import static com.seed4j.modules.shared.lintstaged.LintStagedShortcuts.stagedFilesFilter;
import static com.seed4j.modules.shared.readme.ReadmeShortcuts.documentation;
import static com.seed4j.modules.shared.readme.ReadmeShortcuts.documentationTitle;
import static com.seed4j.modules.typescript.common.EslintShortcuts.eslintTypescriptRule;
import static com.seed4j.modules.typescript.common.TsConfigShortcuts.tsConfigCompilerOption;
import static com.seed4j.modules.typescript.common.VitestShortcuts.vitestCoverageExclusion;

import com.seed4j.api.Seed4JModule;
import com.seed4j.api.file.Seed4JDestination;
import com.seed4j.api.file.Seed4JSource;
import com.seed4j.api.nodejs.NodeLazyPackagesInstaller;
import com.seed4j.api.properties.Seed4JModuleProperties;
import com.seed4j.api.resource.Seed4JModuleServices;
import java.util.function.Consumer;

class VueModuleFactory {

  private static final Seed4JSource SOURCE = from("client/vue");
  private static final Seed4JSource APP_SOURCE = from("client/vue/webapp/app");
  private static final Seed4JSource PIQURE_SOURCE = from("client/common/piqure");
  private static final Seed4JSource DOCUMENTATION_SOURCE = SOURCE.append("documentation");
  private static final Seed4JSource IMAGE_SOURCE = SOURCE.append("webapp/content/images");

  private static final Seed4JDestination MAIN_DESTINATION = to("src/main/webapp/app");
  private static final Seed4JDestination TEST_DESTINATION = to("src/test/webapp");

  private final NodeLazyPackagesInstaller nodeLazyPackagesInstaller;

  VueModuleFactory(Seed4JModuleServices services) {
    this.nodeLazyPackagesInstaller = services.nodeLazyPackagesInstaller();
  }

  Seed4JModule buildModule(Seed4JModuleProperties properties) {
    // @formatter:off
    return moduleBuilder(properties)
      .with(preCommitActions(stagedFilesFilter("{src/**/,}*.{ts,vue}"), preCommitCommands("eslint --fix", "prettier --write")))
      .with(documentation(documentationTitle("Vue"), DOCUMENTATION_SOURCE.file("vue.md")))
      .packageJson()
        .removeDevDependency(packageName("@tsconfig/recommended"))
        .addDependency(packageName("vue"), VUE)
        .addDependency(packageName("axios"), VUE)
        .addDependency(packageName("piqure"), COMMON)
        .addDevDependency(packageName("@vitejs/plugin-vue"), VUE)
        .addDevDependency(packageName("@vue/test-utils"), VUE)
        .addDevDependency(packageName("@vue/tsconfig"), VUE)
        .addDevDependency(packageName("eslint-plugin-vue"), VUE)
        .addDevDependency(packageName("jsdom"), COMMON)
        .addDevDependency(packageName("vite"), COMMON)
        .addDevDependency(packageName("vue-tsc"), VUE)
        .addScript(scriptKey("build"), scriptCommand("npm-run-all build:*"))
        .addScript(scriptKey("build:tsc"), scriptCommand("vue-tsc -p tsconfig.build.json --noEmit"))
        .addScript(scriptKey("build:vite"), scriptCommand("vite build --emptyOutDir"))
        .addScript(scriptKey("dev"), scriptCommand("npm-run-all --parallel dev:*"))
        .addScript(scriptKey("dev:vite"), scriptCommand("vite"))
        .addScript(scriptKey("preview"), scriptCommand("vite preview"))
        .addScript(scriptKey("start"), scriptCommand("vite"))
        .addScript(scriptKey("watch:tsc"), runScriptCommandWith(properties.nodePackageManager(), "build:tsc -- --watch"))
        .and()
      .postActions()
        .add(context -> nodeLazyPackagesInstaller.runInstallIn(context.projectFolder(), properties.nodePackageManager()))
        .and()
      .files()
        .add(SOURCE.file("tsconfig.build.json"), to("tsconfig.build.json"))
        .batch(SOURCE, to("."))
          .addTemplate("vite.config.ts")
          .and()
        .add(SOURCE.template("webapp/index.html"), to("src/main/webapp/index.html"))
        .batch(APP_SOURCE, MAIN_DESTINATION)
          .addTemplate("env.d.ts")
          .addTemplate("main.ts")
          .addTemplate("AppVue.vue")
          .and()
        .batch(PIQURE_SOURCE, MAIN_DESTINATION)
          .addTemplate("injections.ts")
        .and()
        .batch(APP_SOURCE.append("home"), MAIN_DESTINATION.append("home"))
          .addTemplate("infrastructure/primary/HomepageVue.vue")
          .and()
        .add(APP_SOURCE.template("shared/http/infrastructure/secondary/AxiosHttp.ts.mustache"), MAIN_DESTINATION.append("shared/http/infrastructure/secondary/AxiosHttp.ts"))
        .batch(IMAGE_SOURCE, to("src/main/webapp/content/images"))
          .addFile("seed4j_logo-name.png")
          .addFile("VueLogo.png")
          .and()
        .add(SOURCE.template("Dummy.spec.ts"), to("src/test/webapp/unit/Dummy.spec.ts"))
        .add(APP_SOURCE.template("test/webapp/unit/shared/http/infrastructure/secondary/AxiosStub.ts.mustache"), TEST_DESTINATION.append("unit/shared/http/infrastructure/secondary/AxiosStub.ts"))
        .and()
      .with(patchEslintConfig(properties))
      .with(patchTsConfig(properties))
      .with(patchVitestConfig(properties))
      .build();
    // @formatter:on
  }

  private Consumer<Seed4JModuleBuilder> patchEslintConfig(Seed4JModuleProperties properties) {
    String vuePluginConfig = """
    \t...vue.configs['flat/recommended'],
    \t{
    \t\tfiles: ['**/*.vue'],
    \t\tlanguageOptions: {
    \t\t\tparserOptions: { parser: '@typescript-eslint/parser' },
    \t\t\tglobals: { ...globals.browser },
    \t\t},
    \t},\
    """.replace("\t", properties.indentation().spaces());
    // @formatter:off
    return moduleBuilder -> moduleBuilder
      .mandatoryReplacements()
        .in(path("eslint.config.js"))
          .add(lineAfterRegex("from '@eslint/js'"), "import vue from 'eslint-plugin-vue';")
          .add(lineAfterRegex("...typescript.configs.recommended"), vuePluginConfig)
          .add(text("files: ['src/*/webapp/**/*.ts']"), "files: ['src/*/webapp/**/*.vue', 'src/*/webapp/**/*.ts']")
          .and()
        .and()
      .with(eslintTypescriptRule("'vue/html-self-closing': 'off'", properties.indentation()))
      .with(eslintTypescriptRule("'@typescript-eslint/no-explicit-any': 'off'", properties.indentation()))
      .with(eslintTypescriptRule("'@typescript-eslint/no-empty-object-type': 'off'", properties.indentation()))
      .with(eslintTypescriptRule("'@typescript-eslint/consistent-type-imports': 'error'", properties.indentation()));
    // @formatter:on
  }

  private Consumer<Seed4JModuleBuilder> patchTsConfig(Seed4JModuleProperties properties) {
    // @formatter:off
    return moduleBuilder -> moduleBuilder
      .mandatoryReplacements()
        .in(path("tsconfig.json"))
          .add(text("@tsconfig/recommended/tsconfig.json"), "@vue/tsconfig/tsconfig.dom.json")
          .add(text("\"types\": ["), "\"types\": [\"vite/client\", ")
          .and()
        .and()
      .with(tsConfigCompilerOption("sourceMap", true, properties.indentation()))
      .with(tsConfigCompilerOption("allowJs", true, properties.indentation()));
    // @formatter:on
  }

  private Consumer<Seed4JModuleBuilder> patchVitestConfig(Seed4JModuleProperties properties) {
    // @formatter:off
    return moduleBuilder -> moduleBuilder
      .mandatoryReplacements()
        .in(path("vitest.config.ts"))
          .add(lineAfterRegex("from 'vitest/config';"), "import vue from '@vitejs/plugin-vue';")
          .add(lineBeforeText("resolve: {"), properties.indentation().spaces() + "plugins: [vue()],")
          .add(text("environment: 'node',"), "environment: 'jsdom',")
        .and()
      .and()
      .with(vitestCoverageExclusion("src/main/webapp/**/*.component.ts"))
      .with(vitestCoverageExclusion("src/main/webapp/app/injections.ts"))
      .with(vitestCoverageExclusion("src/main/webapp/app/main.ts"))
      .with(vitestCoverageExclusion("src/main/webapp/app/shared/http/infrastructure/secondary/AxiosHttp.ts"));
    // @formatter:on
  }
}
