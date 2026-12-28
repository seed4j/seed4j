package com.seed4j.api.gradleplugin;

public sealed interface GradleProfilePlugin extends GradlePlugin permits GradleCorePlugin, GradleCommunityProfilePlugin {}
