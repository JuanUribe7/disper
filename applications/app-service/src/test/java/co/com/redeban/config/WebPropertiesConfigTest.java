package co.com.redeban.config;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import static org.junit.jupiter.api.Assertions.*;

class WebPropertiesConfigTest {

  @Test
  void testWebPropertiesConfig() {
    AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(WebPropertiesConfig.class);
    WebPropertiesConfig webPropertiesConfig = context.getBean(WebPropertiesConfig.class);
    assertNotNull(webPropertiesConfig);
    assertInstanceOf(WebPropertiesConfig.class, webPropertiesConfig);
    context.close();
  }

}