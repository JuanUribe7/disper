package co.com.redeban.config;

import co.com.redeban.model.cache.CacheGateway;
import co.com.redeban.model.disbursement.gateways.DisbursementRepository;
import co.com.redeban.model.disbursementmessage.gateways.DisbursementMessageSender;
import co.com.redeban.model.disburser.gateways.DisburserRepository;
import co.com.redeban.model.logger.Logger;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

public class UseCasesConfigTest {

  @Test
  void testUseCaseBeansExist() {
    try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(TestConfig.class)) {
      String[] beanNames = context.getBeanDefinitionNames();

      boolean useCaseBeanFound = false;
      for (String beanName : beanNames) {
        if (beanName.endsWith("UseCase")) {
          useCaseBeanFound = true;
          break;
        }
      }

      assertTrue(useCaseBeanFound, "No beans ending with 'Use Case' were found");
    }
  }

  @Configuration
  @Import(UseCasesConfig.class)
  static class TestConfig {

    @Bean
    public DisburserRepository disburserRepository() {
      return mock(DisburserRepository.class);
    }

    @Bean
    public DisbursementMessageSender disbursementMessageSender() {
      return mock(DisbursementMessageSender.class);
    }

    @Bean
    public CacheGateway cacheGateway() {
      return mock(CacheGateway.class);
    }

    @Bean
    public Logger logger() {
      return mock(Logger.class);
    }

    @Bean
    public DisbursementRepository disbursementRepository() {
      return mock(DisbursementRepository.class);
    }
  }

  static class MyUseCase {
    public String execute() {
      return "MyUseCase Test";
    }
  }
}