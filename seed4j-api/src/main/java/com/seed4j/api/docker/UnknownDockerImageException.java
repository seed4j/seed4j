package com.seed4j.api.docker;

import com.seed4j.api.error.Seed4JException;

public class UnknownDockerImageException extends Seed4JException {

  public UnknownDockerImageException(DockerImageName imageName) {
    super(technical(DockerErrorKey.UNKNOWN_DOCKER_IMAGE).message(buildMessage(imageName)).addParameter("imageName", imageName.get()));
  }

  private static String buildMessage(DockerImageName imageName) {
    return new StringBuilder()
      .append("Can't find image ")
      .append(imageName.get())
      .append(", declare it in your dependencies versions files (Dockerfile)")
      .toString();
  }
}
