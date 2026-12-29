package com.seed4j.api.gradleplugin;

public sealed interface GradleMainBuildPlugin extends GradlePlugin permits GradleCorePlugin, GradleCommunityPlugin {}
