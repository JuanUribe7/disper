package co.com.redeban.model.logger;

public interface Logger {
  void info(String message);
  void info(String message, Object arg);
  void info(String message, Object... args);

  void warn(String message);
  void warn(String message, Object arg);
  void warn(String message, Object... args);

  void error(String message);
  void error(String message, Object arg);
  void error(String message, Object... args);

  void debug(String message);
  void debug(String message, Object arg);
  void debug(String message, Object... args);
}
