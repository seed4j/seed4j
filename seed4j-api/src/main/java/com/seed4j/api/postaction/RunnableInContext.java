package com.seed4j.api.postaction;

@FunctionalInterface
public interface RunnableInContext {
  void run(Seed4JModuleExecutionContext context);
}
