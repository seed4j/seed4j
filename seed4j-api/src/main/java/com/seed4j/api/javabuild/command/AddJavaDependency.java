package com.seed4j.api.javabuild.command;

import com.seed4j.api.javadependency.JavaDependency;

public sealed interface AddJavaDependency permits AddDirectJavaDependency, AddJavaDependencyManagement {
  JavaDependency dependency();
}
