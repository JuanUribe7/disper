package co.com.redeban.config;

import co.com.redeban.model.logger.Logger;
import co.com.redeban.slf4jlogger.Slf4jLogger;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LoggerConfig {

  @Bean
  public Logger logger() {
    return new Slf4jLogger(LoggerConfig.class);
  }
}
