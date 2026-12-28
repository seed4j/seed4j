package com.seed4j.api.javabuild.command;

import com.seed4j.api.error.Assert;
import com.seed4j.api.javadependency.JavaAnnotationProcessor;

public record AddJavaAnnotationProcessor(JavaAnnotationProcessor annotationProcessor) implements JavaBuildCommand {
  public AddJavaAnnotationProcessor {
    Assert.notNull("annotationProcessor", annotationProcessor);
  }
}
