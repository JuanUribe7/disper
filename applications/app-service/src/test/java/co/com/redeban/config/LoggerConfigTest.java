package co.com.redeban.config;

import co.com.redeban.model.logger.Logger;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import static org.junit.jupiter.api.Assertions.*;

class LoggerConfigTest {

  @Test
  void testLoggerConfig() {
    AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(LoggerConfig.class);
    Logger logger = context.getBean(Logger.class);
    assertNotNull(logger);
    assertInstanceOf(Logger.class, logger);
    context.close();
  }

}