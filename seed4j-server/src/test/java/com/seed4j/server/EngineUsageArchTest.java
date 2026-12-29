package com.seed4j.server;

import static com.tngtech.archunit.base.DescribedPredicate.not;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.belongToAnyOf;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.seed4j.engine.Seed4JEngine;
import com.seed4j.engine.Seed4JEngine.Seed4JEngineBuilder;
import com.seed4j.engine.shared.ExcludeFromGeneratedCodeCoverage;
import com.seed4j.engine.shared.Seed4JCollections;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import java.lang.reflect.Constructor;
import java.lang.reflect.Executable;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.WildcardType;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

@UnitTest
class EngineUsageArchTest {

  private static final String ENGINE_PACKAGE = "com.seed4j.engine";

  private static final JavaClasses serverClasses = new ClassFileImporter().importPath(Path.of("target", "classes"));

  @Test
  void shouldOnlyUseEngineApi() {
    noClasses()
      .should()
      .dependOnClassesThat(resideInAPackage(ENGINE_PACKAGE + "..").and(not(belongToAnyOf(engineApi()))))
      .because("the server should only use Seed4JEngine and the types of its signatures (and the engine shared utilities)")
      .check(serverClasses);
  }

  private static Class<?>[] engineApi() {
    Set<Class<?>> api = new LinkedHashSet<>(Set.of(ExcludeFromGeneratedCodeCoverage.class, Seed4JCollections.class));
    Deque<Class<?>> toVisit = new ArrayDeque<>(Set.of(Seed4JEngine.class, Seed4JEngineBuilder.class));

    while (!toVisit.isEmpty()) {
      Class<?> type = toVisit.pop();
      if (api.add(type)) {
        signatureTypes(type).filter(EngineUsageArchTest::inEngine).forEach(toVisit::push);
      }
    }

    return api.toArray(Class<?>[]::new);
  }

  private static Stream<Class<?>> signatureTypes(Class<?> type) {
    Stream<Executable> executables = Stream.concat(Arrays.stream(type.getMethods()), Arrays.stream(type.getConstructors()));
    Stream<Class<?>> permitted = type.isSealed() ? Arrays.stream(type.getPermittedSubclasses()) : Stream.of();

    return Stream.concat(
      executables.filter(executable -> Modifier.isPublic(executable.getModifiers())).flatMap(EngineUsageArchTest::executableTypes),
      permitted
    );
  }

  private static Stream<Class<?>> executableTypes(Executable executable) {
    Stream<Type> returned = switch (executable) {
      case Method method -> Stream.of(method.getGenericReturnType());
      case Constructor<?> _ -> Stream.of();
    };

    return Stream.concat(returned, Arrays.stream(executable.getGenericParameterTypes())).flatMap(EngineUsageArchTest::classes);
  }

  private static Stream<Class<?>> classes(Type type) {
    return switch (type) {
      case Class<?> clazz -> Stream.of(clazz);
      case ParameterizedType parameterized -> Stream.concat(
        classes(parameterized.getRawType()),
        Arrays.stream(parameterized.getActualTypeArguments()).flatMap(EngineUsageArchTest::classes)
      );
      case WildcardType wildcard -> Stream.concat(
        Arrays.stream(wildcard.getUpperBounds()),
        Arrays.stream(wildcard.getLowerBounds())
      ).flatMap(EngineUsageArchTest::classes);
      case GenericArrayType array -> classes(array.getGenericComponentType());
      default -> Stream.of();
    };
  }

  private static boolean inEngine(Class<?> type) {
    return type.getPackageName().startsWith(ENGINE_PACKAGE);
  }
}
