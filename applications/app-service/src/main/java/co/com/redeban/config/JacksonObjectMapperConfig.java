package co.com.redeban.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JacksonObjectMapperConfig {

  @Bean
  public ObjectMapper jacksonMapper() {
    return new ObjectMapper();
  }
}
