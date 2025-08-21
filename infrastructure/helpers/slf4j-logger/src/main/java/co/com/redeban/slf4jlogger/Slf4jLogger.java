package co.com.redeban.slf4jlogger;

import co.com.redeban.model.logger.Logger;
import org.slf4j.LoggerFactory;

public class Slf4jLogger implements Logger {
  private final org.slf4j.Logger logger;

  public Slf4jLogger(Class<?> clazz) {
    this.logger = LoggerFactory.getLogger(clazz);
  }

  @Override
  public void info(String message) {
    logger.info(message);
  }

  @Override
  public void info(String message, Object arg) {
    logger.info(message, arg);
  }

  @Override
  public void info(String message, Object... args) {
    logger.info(message, args);
  }

  @Override
  public void warn(String message) {
    logger.warn(message);
  }

  @Override
  public void warn(String message, Object arg) {
    logger.warn(message, arg);
  }

  @Override
  public void warn(String message, Object... args) {
    logger.warn(message, args);
  }

  @Override
  public void error(String message) {
    logger.error(message);
  }

  @Override
  public void error(String message, Object arg) {
    logger.error(message, arg);
  }

  @Override
  public void error(String message, Object... args) {
    logger.error(message, args);
  }

  @Override
  public void debug(String message) {
    logger.debug(message);
  }

  @Override
  public void debug(String message, Object arg) {
    logger.debug(message, arg);
  }

  @Override
  public void debug(String message, Object... args) {
    logger.debug(message, args);
  }
}
