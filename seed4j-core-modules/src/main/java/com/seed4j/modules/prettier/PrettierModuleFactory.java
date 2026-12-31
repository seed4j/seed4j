package com.seed4j.modules.prettier;

import static com.seed4j.api.Seed4JModule.from;
import static com.seed4j.api.Seed4JModule.moduleBuilder;
import static com.seed4j.api.Seed4JModule.packageName;
import static com.seed4j.api.Seed4JModule.scriptCommand;
import static com.seed4j.api.Seed4JModule.scriptKey;
import static com.seed4j.api.Seed4JModule.to;
import static com.seed4j.modules.shared.dependencies.Seed4JNodePackagesVersionSource.COMMON;
import static com.seed4j.modules.shared.lintstaged.LintStagedShortcuts.preCommitActions;
import static com.seed4j.modules.shared.lintstaged.LintStagedShortcuts.preCommitCommands;
import static com.seed4j.modules.shared.lintstaged.LintStagedShortcuts.stagedFilesFilter;

import com.seed4j.api.Seed4JModule;
import com.seed4j.api.error.Assert;
import com.seed4j.api.file.Seed4JDestination;
import com.seed4j.api.file.Seed4JSource;
import com.seed4j.api.nodejs.NodeLazyPackagesInstaller;
import com.seed4j.api.properties.Seed4JModuleProperties;
import com.seed4j.api.resource.Seed4JModuleServices;

class PrettierModuleFactory {

  private static final Seed4JSource SOURCE = from("prettier");
  private static final Seed4JDestination DESTINATION = to(".");

  private final NodeLazyPackagesInstaller nodeLazyPackagesInstaller;

  PrettierModuleFactory(Seed4JModuleServices services) {
    this.nodeLazyPackagesInstaller = services.nodeLazyPackagesInstaller();
  }

  Seed4JModule buildModule(Seed4JModuleProperties properties) {
    Assert.notNull("properties", properties);

    // @formatter:off
    return moduleBuilder(properties)
      .context()
        .put("dasherizedBaseName", properties.projectBaseName().kebabCase())
        .put("endOfLine", endOfLine(properties))
        .and()
      .files()
        .batch(SOURCE, DESTINATION)
          .addFile(".prettierignore")
          .addTemplate(".prettierrc")
          .and()
        .and()
      .packageJson()
        .addDevDependency(packageName("@prettier/plugin-xml"), COMMON)
        .addDevDependency(packageName("prettier"), COMMON)
        .addDevDependency(packageName("prettier-plugin-gherkin"), COMMON)
        .addDevDependency(packageName("prettier-plugin-java"), COMMON)
        .addDevDependency(packageName("prettier-plugin-organize-imports"), COMMON)
        .addDevDependency(packageName("prettier-plugin-packagejson"), COMMON)
        .addDevDependency(packageName("prettier-plugin-toml"), COMMON)
        .addScript(scriptKey("prettier:check"), scriptCommand("prettier --check ."))
        .addScript(scriptKey("prettier:format"), scriptCommand("prettier --write ."))
        .and()
      .postActions()
        .add(context -> nodeLazyPackagesInstaller.runInstallIn(context.projectFolder(), properties.nodePackageManager()))
        .and()
      .with(preCommitActions(stagedFilesFilter("*.{md,json*,yml,html,css,scss,java,xml,feature,toml}"), preCommitCommands("['prettier --write']")))
      .build();
    // @formatter:on
  }

  private String endOfLine(Seed4JModuleProperties properties) {
    return properties.getOrDefaultString("endOfLine", "lf");
  }
}
