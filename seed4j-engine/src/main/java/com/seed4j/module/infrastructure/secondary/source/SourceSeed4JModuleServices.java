package com.seed4j.module.infrastructure.secondary.source;

import com.seed4j.module.domain.docker.DockerImages;
import com.seed4j.module.domain.nodejs.NodeLazyPackagesInstaller;
import com.seed4j.module.domain.nodejs.NodeVersions;
import com.seed4j.module.domain.resource.Seed4JModuleServices;

/**
 * The services given to the modules of a source: the dependencies versions are resolved from this source first.
 */
public record SourceSeed4JModuleServices(
  DockerImages dockerImages,
  NodeVersions nodeVersions,
  NodeLazyPackagesInstaller nodeLazyPackagesInstaller
) implements Seed4JModuleServices {}
