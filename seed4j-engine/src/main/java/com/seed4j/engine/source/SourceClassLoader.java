package com.seed4j.engine.source;

import com.seed4j.api.error.GeneratorException;
import com.seed4j.engine.shared.ExcludeFromGeneratedCodeCoverage;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.jspecify.annotations.Nullable;

/**
 * The class loader of a loaded module source: looks in the jars and folders of the source first, except for the classes
 * shared with the host (the JDK, seed4j-api and the logging API), always taken from the host. The JDK classes are the
 * ones of the packages of the boot modules, not only {@code java.*}: a source jar can hold a copy of {@code javax.xml}.
 */
final class SourceClassLoader extends URLClassLoader {

  private static final List<String> SHARED_PREFIXES = List.of("java.", "com.seed4j.api.", "org.slf4j.");
  private static final Set<String> JDK_PACKAGES = ModuleLayer.boot()
    .modules()
    .stream()
    .flatMap(module -> module.getPackages().stream())
    .collect(Collectors.toUnmodifiableSet());

  SourceClassLoader(String name, List<Path> paths, ClassLoader host) {
    super(name, urls(paths), host);
  }

  private static URL[] urls(List<Path> paths) {
    return paths.stream().map(SourceClassLoader::url).toArray(URL[]::new);
  }

  @ExcludeFromGeneratedCodeCoverage(reason = "A path always has a file URL")
  private static URL url(Path path) {
    try {
      return path.toUri().toURL();
    } catch (MalformedURLException e) {
      throw GeneratorException.technicalError("Can't read the source path " + path + ": " + e.getMessage(), e);
    }
  }

  @Override
  protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
    synchronized (getClassLoadingLock(name)) {
      Class<?> loaded = findLoadedClass(name);
      if (loaded == null) {
        loaded = isShared(name) ? getParent().loadClass(name) : ownFirst(name);
      }

      if (resolve) {
        resolveClass(loaded);
      }

      return loaded;
    }
  }

  private Class<?> ownFirst(String name) throws ClassNotFoundException {
    try {
      return findClass(name);
    } catch (ClassNotFoundException e) {
      return getParent().loadClass(name);
    }
  }

  private static boolean isShared(String className) {
    return SHARED_PREFIXES.stream().anyMatch(className::startsWith) || JDK_PACKAGES.contains(packageName(className));
  }

  private static String packageName(String className) {
    int lastDot = className.lastIndexOf('.');
    if (lastDot == -1) {
      return "";
    }

    return className.substring(0, lastDot);
  }

  @Override
  public @Nullable URL getResource(String name) {
    URL own = findResource(name);
    if (own != null) {
      return own;
    }

    return getParent().getResource(name);
  }

  @Override
  public Enumeration<URL> getResources(String name) throws IOException {
    return Collections.enumeration(
      Stream.concat(Collections.list(findResources(name)).stream(), Collections.list(getParent().getResources(name)).stream()).toList()
    );
  }
}
