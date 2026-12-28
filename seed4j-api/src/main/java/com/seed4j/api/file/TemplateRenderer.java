package com.seed4j.api.file;

import com.seed4j.api.Seed4JModuleContext;
import com.seed4j.api.error.Assert;
import java.util.Map;

public interface TemplateRenderer {
  TemplateRenderer NOOP = (templateContent, context) -> templateContent;

  String render(String templateContent, Map<String, ?> context);

  default String render(String templateContent, Seed4JModuleContext context) {
    Assert.notNull("context", context);

    return render(templateContent, context.get());
  }
}
