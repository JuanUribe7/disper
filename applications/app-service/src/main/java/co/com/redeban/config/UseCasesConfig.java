package co.com.redeban.config;

import co.com.redeban.model.cache.CacheGateway;
import co.com.redeban.model.disbursement.gateways.DisbursementRepository;
import co.com.redeban.model.disbursementmessage.gateways.DisbursementMessageSender;
import co.com.redeban.model.disburser.gateways.DisburserRepository;
import co.com.redeban.model.logger.Logger;
import co.com.redeban.usecase.disburser.DisburserUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;

@Configuration
@ComponentScan(basePackages = "co.com.redeban.usecase",
    includeFilters = {
        @ComponentScan.Filter(type = FilterType.REGEX, pattern = "^.+UseCase$")
    },
    useDefaultFilters = false)
public class UseCasesConfig {

  @Bean
  public DisburserUseCase disburserUseCase(DisburserRepository disburserRepository,
                                           DisbursementMessageSender disbursementMessageSender,
                                           CacheGateway cacheGateway,
                                           Logger logger,
                                           DisbursementRepository disbursementRepository) {
    return new DisburserUseCase(disburserRepository, disbursementRepository, disbursementMessageSender, cacheGateway, logger);
  }
}
