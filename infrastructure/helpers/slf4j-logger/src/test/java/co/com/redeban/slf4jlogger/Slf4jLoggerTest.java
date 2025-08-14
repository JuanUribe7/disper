package co.com.redeban.slf4jlogger;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.slf4j.Logger;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;

class Slf4jLoggerTest {

  @Mock
  private Logger mockSlf4jLogger;

  private Slf4jLogger slf4jLogger;

  @BeforeEach
  void setUp() throws Exception {
    MockitoAnnotations.openMocks(this);

    slf4jLogger = new Slf4jLogger(Slf4jLoggerTest.class);

    Field loggerField = Slf4jLogger.class.getDeclaredField("logger");
    loggerField.setAccessible(true);
    loggerField.set(slf4jLogger, mockSlf4jLogger);
  }

  @Test
  void testConstructor() {
    // Create a new instance to test the constructor
    Slf4jLogger logger = new Slf4jLogger(Slf4jLoggerTest.class);

    // Verify that the logger was initialized
    try {
      Field loggerField = Slf4jLogger.class.getDeclaredField("logger");
      loggerField.setAccessible(true);
      assertNotNull(loggerField.get(logger));
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  // INFO tests
  @Test
  void infoWithMessage() {
    String message = "Info message";
    slf4jLogger.info(message);
    verify(mockSlf4jLogger).info(message);
  }

  @Test
  void infoWithMessageAndArg() {
    String message = "Info message {}";
    String arg = "test";
    slf4jLogger.info(message, arg);
    verify(mockSlf4jLogger).info(message, arg);
  }

  @Test
  void infoWithMessageAndArgs() {
    String message = "Info message {} {}";
    Object[] args = {"arg1", "arg2"};
    slf4jLogger.info(message, args);
    verify(mockSlf4jLogger).info(message, args);
  }

  // WARN tests
  @Test
  void warnWithMessage() {
    String message = "Warn message";
    slf4jLogger.warn(message);
    verify(mockSlf4jLogger).warn(message);
  }

  @Test
  void warnWithMessageAndArg() {
    String message = "Warn message {}";
    String arg = "test";
    slf4jLogger.warn(message, arg);
    verify(mockSlf4jLogger).warn(message, arg);
  }

  @Test
  void warnWithMessageAndArgs() {
    String message = "Warn message {} {}";
    Object[] args = {"arg1", "arg2"};
    slf4jLogger.warn(message, args);
    verify(mockSlf4jLogger).warn(message, args);
  }

  // ERROR tests
  @Test
  void errorWithMessage() {
    String message = "Error message";
    slf4jLogger.error(message);
    verify(mockSlf4jLogger).error(message);
  }

  @Test
  void errorWithMessageAndArg() {
    String message = "Error message {}";
    String arg = "test";
    slf4jLogger.error(message, arg);
    verify(mockSlf4jLogger).error(message, arg);
  }

  @Test
  void errorWithMessageAndArgs() {
    String message = "Error message {} {}";
    Object[] args = {"arg1", "arg2"};
    slf4jLogger.error(message, args);
    verify(mockSlf4jLogger).error(message, args);
  }

  // DEBUG tests
  @Test
  void debugWithMessage() {
    String message = "Debug message";
    slf4jLogger.debug(message);
    verify(mockSlf4jLogger).debug(message);
  }

  @Test
  void debugWithMessageAndArg() {
    String message = "Debug message {}";
    String arg = "test";
    slf4jLogger.debug(message, arg);
    verify(mockSlf4jLogger).debug(message, arg);
  }

  @Test
  void debugWithMessageAndArgs() {
    String message = "Debug message {} {}";
    Object[] args = {"arg1", "arg2"};
    slf4jLogger.debug(message, args);
    verify(mockSlf4jLogger).debug(message, args);
  }
}