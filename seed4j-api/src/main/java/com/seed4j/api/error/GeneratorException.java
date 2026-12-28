package com.seed4j.api.error;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import org.jspecify.annotations.Nullable;

public class GeneratorException extends RuntimeException {

  private final ErrorKey key;
  private final ErrorCause errorCause;
  private final Map<String, String> parameters;

  protected GeneratorException(GeneratorExceptionBuilder builder) {
    super(buildMessage(builder), builder.cause);
    key = buildKey(builder);
    errorCause = buildErrorCause(builder);
    parameters = Collections.unmodifiableMap(builder.parameters);
  }

  private static String buildMessage(GeneratorExceptionBuilder builder) {
    Assert.notNull("builder", builder);

    if (builder.message == null) {
      return "An error occurred";
    }

    return builder.message;
  }

  private ErrorKey buildKey(GeneratorExceptionBuilder builder) {
    if (builder.key == null) {
      return StandardErrorKey.INTERNAL_SERVER_ERROR;
    }

    return builder.key;
  }

  private ErrorCause buildErrorCause(GeneratorExceptionBuilder builder) {
    if (builder.errorCause == null) {
      return ErrorCause.TECHNICAL;
    }

    return builder.errorCause;
  }

  public static GeneratorExceptionBuilder technical(ErrorKey key) {
    return builder(key).errorCause(ErrorCause.TECHNICAL);
  }

  public static GeneratorExceptionBuilder userInput(ErrorKey key) {
    return builder(key).errorCause(ErrorCause.USER_INPUT);
  }

  public static GeneratorException technicalError(String message) {
    return technicalError(message, null);
  }

  public static GeneratorException technicalError(@Nullable String message, @Nullable Throwable cause) {
    return builder(StandardErrorKey.INTERNAL_SERVER_ERROR).message(message).cause(cause).build();
  }

  public static GeneratorExceptionBuilder builder(@Nullable ErrorKey key) {
    return new GeneratorExceptionBuilder(key);
  }

  public ErrorKey key() {
    return key;
  }

  public ErrorCause errorCause() {
    return errorCause;
  }

  public Map<String, String> parameters() {
    return parameters;
  }

  public static final class GeneratorExceptionBuilder {

    private final @Nullable ErrorKey key;
    private final Map<String, String> parameters = new HashMap<>();

    private @Nullable String message;
    private @Nullable Throwable cause;
    private @Nullable ErrorCause errorCause;

    private GeneratorExceptionBuilder(@Nullable ErrorKey key) {
      this.key = key;
    }

    public GeneratorExceptionBuilder message(@Nullable String message) {
      this.message = message;

      return this;
    }

    public GeneratorExceptionBuilder cause(@Nullable Throwable cause) {
      this.cause = cause;

      return this;
    }

    public GeneratorExceptionBuilder addParameters(Map<String, String> parameters) {
      Assert.notNull("parameters", parameters);

      parameters.forEach(this::addParameter);

      return this;
    }

    public GeneratorExceptionBuilder addParameter(String key, String value) {
      Assert.notBlank("key", key);
      Assert.notNull("value", value);

      parameters.put(key, value);

      return this;
    }

    public GeneratorExceptionBuilder errorCause(ErrorCause errorCause) {
      this.errorCause = errorCause;

      return this;
    }

    public GeneratorException build() {
      return new GeneratorException(this);
    }
  }
}
