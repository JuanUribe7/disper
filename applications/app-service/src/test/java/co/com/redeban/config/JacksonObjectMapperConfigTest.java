package co.com.redeban.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import static org.junit.jupiter.api.Assertions.*;

class JacksonObjectMapperConfigTest {

  @Test
  void testJacksonObjectMapperBean() {
    AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(JacksonObjectMapperConfig.class);
    ObjectMapper jacksonObjectMapper = context.getBean(ObjectMapper.class);
    assertNotNull(jacksonObjectMapper);
    assertInstanceOf(ObjectMapper.class, jacksonObjectMapper);
    context.close();
  }
}