package com.seed4j.server.shared.error.infrastructure.primary;

import static org.mockito.Mockito.mock;

import ch.qos.logback.classic.Level;
import com.seed4j.api.error.AssertionErrorType;
import com.seed4j.api.error.AssertionException;
import com.seed4j.server.Logs;
import com.seed4j.server.LogsSpy;
import com.seed4j.server.LogsSpyExtension;
import com.seed4j.server.UnitTest;
import com.seed4j.server.shared.error_generator.domain.MissingMandatoryValueFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.context.MessageSource;

@UnitTest
@ExtendWith(LogsSpyExtension.class)
class AssertionErrorsHandlerTest {

  private static final AssertionErrorsHandler handler = new AssertionErrorsHandler(mock(MessageSource.class));

  @Logs
  private LogsSpy logs;

  @Test
  void shouldLogPrimaryAssertionExceptionInInfo() {
    handler.handleAssertionError(new DefaultAssertionException());

    logs.shouldHave(Level.INFO, "Oops");
  }

  @Test
  void shouldLogDomainAssertionExceptionInError() {
    handler.handleAssertionError(MissingMandatoryValueFactory.missingMandatoryValue());

    logs.shouldHave(Level.ERROR, "mandatory");
  }

  private static final class DefaultAssertionException extends AssertionException {

    private DefaultAssertionException() {
      super("field", "Oops");
    }

    @Override
    public AssertionErrorType type() {
      return AssertionErrorType.MISSING_MANDATORY_VALUE;
    }
  }
}
