package com.seed4j.module.infrastructure.secondary.javadependency;

import com.seed4j.engine.javabuild.ProjectJavaDependenciesRepository;
import com.seed4j.engine.javabuild.Seed4JJavaDependenciesRepository;
import com.seed4j.engine.javabuild.maven.MavenProjectJavaDependenciesRepository;
import java.util.List;

public final class JavaDependenciesFixture {

  private JavaDependenciesFixture() {}

  public static ProjectJavaDependenciesRepository projectVersionsRepository() {
    return new Seed4JJavaDependenciesRepository(List.of(new MavenProjectJavaDependenciesRepository()));
  }
}
