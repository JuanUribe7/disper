package co.com.redeban.config;

import co.com.redeban.model.cache.CacheGateway;
import co.com.redeban.model.payer.gateways.PayerRepository;
import co.com.redeban.model.payout.gateways.PayoutRepository;
import co.com.redeban.model.disbursementmessage.gateways.PayoutMessageSender;
import co.com.redeban.model.logger.Logger;
import co.com.redeban.model.transaction.gateways.TransactionRepository;
import co.com.redeban.usecase.payer.PayerUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UseCasesConfig {

  @Bean
  public PayerUseCase PayerUseCase(PayerRepository payerRepository,
                                   PayoutMessageSender payoutMessageSender,
                                   CacheGateway cacheGateway,
                                   Logger logger,
                                   PayoutRepository payoutRepository,
                                   TransactionRepository transactionRepository) {
    return new PayerUseCase(payerRepository, payoutRepository, payoutMessageSender, transactionRepository, cacheGateway, logger);
  }
}
