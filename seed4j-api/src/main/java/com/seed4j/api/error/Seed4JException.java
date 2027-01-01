package com.seed4j.api.error;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import org.jspecify.annotations.Nullable;

public class Seed4JException extends RuntimeException {

  private final ErrorKey key;
  private final ErrorCause errorCause;
  private final Map<String, String> parameters;

  protected Seed4JException(Seed4JExceptionBuilder builder) {
    super(buildMessage(builder), builder.cause);
    key = buildKey(builder);
    errorCause = buildErrorCause(builder);
    parameters = Collections.unmodifiableMap(builder.parameters);
  }

  private static String buildMessage(Seed4JExceptionBuilder builder) {
    Assert.notNull("builder", builder);

    if (builder.message == null) {
      return "An error occurred";
    }

    return builder.message;
  }

  private ErrorKey buildKey(Seed4JExceptionBuilder builder) {
    if (builder.key == null) {
      return StandardErrorKey.INTERNAL_SERVER_ERROR;
    }

    return builder.key;
  }

  private ErrorCause buildErrorCause(Seed4JExceptionBuilder builder) {
    if (builder.errorCause == null) {
      return ErrorCause.TECHNICAL;
    }

    return builder.errorCause;
  }

  public static Seed4JExceptionBuilder technical(ErrorKey key) {
    return builder(key).errorCause(ErrorCause.TECHNICAL);
  }

  public static Seed4JExceptionBuilder userInput(ErrorKey key) {
    return builder(key).errorCause(ErrorCause.USER_INPUT);
  }

  public static Seed4JException technicalError(String message) {
    return technicalError(message, null);
  }

  public static Seed4JException technicalError(@Nullable String message, @Nullable Throwable cause) {
    return builder(StandardErrorKey.INTERNAL_SERVER_ERROR).message(message).cause(cause).build();
  }

  public static Seed4JExceptionBuilder builder(@Nullable ErrorKey key) {
    return new Seed4JExceptionBuilder(key);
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

  public static final class Seed4JExceptionBuilder {

    private final @Nullable ErrorKey key;
    private final Map<String, String> parameters = new HashMap<>();

    private @Nullable String message;
    private @Nullable Throwable cause;
    private @Nullable ErrorCause errorCause;

    private Seed4JExceptionBuilder(@Nullable ErrorKey key) {
      this.key = key;
    }

    public Seed4JExceptionBuilder message(@Nullable String message) {
      this.message = message;

      return this;
    }

    public Seed4JExceptionBuilder cause(@Nullable Throwable cause) {
      this.cause = cause;

      return this;
    }

    public Seed4JExceptionBuilder addParameters(Map<String, String> parameters) {
      Assert.notNull("parameters", parameters);

      parameters.forEach(this::addParameter);

      return this;
    }

    public Seed4JExceptionBuilder addParameter(String key, String value) {
      Assert.notBlank("key", key);
      Assert.notNull("value", value);

      parameters.put(key, value);

      return this;
    }

    public Seed4JExceptionBuilder errorCause(ErrorCause errorCause) {
      this.errorCause = errorCause;

      return this;
    }

    public Seed4JException build() {
      return new Seed4JException(this);
    }
  }
}
