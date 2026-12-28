package com.seed4j.module.infrastructure.primary;

import com.seed4j.module.domain.resource.Seed4JHiddenModules;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties("seed4j")
record Seed4JEngineProperties(@DefaultValue HiddenResources hiddenResources, @DefaultValue("presets") String presetFolder) {
  Seed4JHiddenModules hiddenModules() {
    return new Seed4JHiddenModules(hiddenResources.slugs(), hiddenResources.tags());
  }

  record HiddenResources(@DefaultValue List<String> slugs, @DefaultValue List<String> tags) {}
}
