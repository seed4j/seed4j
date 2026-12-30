package com.seed4j.engine;

import static com.seed4j.engine.source.SourceJars.moduleProvider;
import static com.seed4j.engine.source.SourceJars.services;

import com.seed4j.api.properties.Seed4JModuleProperties;
import com.seed4j.api.resource.Seed4JModuleResourceProvider;
import com.seed4j.engine.source.SourceJars;
import java.nio.file.Path;
import java.util.Map;

/**
 * Jars of module sources for the engine tests: a module {@code loaded-module} writing {@code LOADED.md} from a template
 * of its own source.
 */
final class TemplateModuleJars {

  private static final String PROVIDER = "com.example.loaded.LoadedModuleResource";
  private static final String TEMPLATE = "generator/loaded/LOADED.md.mustache";

  private TemplateModuleJars() {}

  static Path moduleJar(Path folder, String name) {
    return SourceJars.jar(
      folder,
      name,
      Map.of(PROVIDER, moduleProvider(PROVIDER, "loaded-module")),
      Map.ofEntries(services(Seed4JModuleResourceProvider.class, PROVIDER))
    );
  }

  static Path templateModuleJar(Path folder, String name) {
    return SourceJars.jar(folder, name, templateModuleSources(), templateModuleResources());
  }

  static Map<String, String> templateModuleSources() {
    return Map.of(
      "com.example.loaded.NotYetLoaded",
      "package com.example.loaded; public class NotYetLoaded {}",
      PROVIDER,
      """
      package com.example.loaded;

      import static com.seed4j.api.Seed4JModule.from;
      import static com.seed4j.api.Seed4JModule.moduleBuilder;
      import static com.seed4j.api.Seed4JModule.to;

      import com.seed4j.api.resource.Seed4JModuleRank;
      import com.seed4j.api.resource.Seed4JModuleResource;
      import com.seed4j.api.resource.Seed4JModuleResourceProvider;
      import com.seed4j.api.resource.Seed4JModuleServices;
      import com.seed4j.api.resource.Seed4JModuleSlugFactory;

      public class LoadedModuleResource implements Seed4JModuleResourceProvider {

        @Override
        public Seed4JModuleResource get(Seed4JModuleServices services) {
          return Seed4JModuleResource.builder()
            .slug(new Seed4JModuleSlugFactory() {
              @Override
              public String get() {
                return "loaded-module";
              }

              @Override
              public Seed4JModuleRank rank() {
                return Seed4JModuleRank.RANK_D;
              }
            })
            .withoutProperties()
            .apiDoc("Loaded", "Loaded module")
            .standalone()
            .tags("loaded")
            .factory(properties ->
              moduleBuilder(properties).files().add(from("loaded/LOADED.md.mustache"), to("LOADED.md")).and().build()
            );
        }
      }
      """
    );
  }

  static Map<String, String> templateModuleResources() {
    return Map.ofEntries(services(Seed4JModuleResourceProvider.class, PROVIDER), Map.entry(TEMPLATE, "Loaded from {{baseName}}\n"));
  }

  static Seed4JModuleProperties properties(Path project) {
    return new Seed4JModuleProperties(project.toString(), false, Map.of("baseName", "myapp"));
  }
}
