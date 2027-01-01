package com.seed4j.server.shared.error.infrastructure.primary;

import static org.mockito.Mockito.mock;

import ch.qos.logback.classic.Level;
import com.seed4j.api.error.Seed4JException;
import com.seed4j.api.error.StandardErrorKey;
import com.seed4j.server.Logs;
import com.seed4j.server.LogsSpy;
import com.seed4j.server.LogsSpyExtension;
import com.seed4j.server.UnitTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.context.MessageSource;

@UnitTest
@ExtendWith(LogsSpyExtension.class)
class Seed4JErrorsHandlerTest {

  private static final Seed4JErrorsHandler handler = new Seed4JErrorsHandler(mock(MessageSource.class));

  @Logs
  private LogsSpy logs;

  @Test
  void shouldLogServerErrorAsError() {
    handler.handleSeed4JException(Seed4JException.technical(StandardErrorKey.INTERNAL_SERVER_ERROR).message("Oops").build());

    logs.shouldHave(Level.ERROR, "Oops");
  }

  @Test
  void shouldLogClientErrorAsInfo() {
    handler.handleSeed4JException(Seed4JException.userInput(StandardErrorKey.BAD_REQUEST).message("Oops").build());

    logs.shouldHave(Level.INFO, "Oops");
  }
}
