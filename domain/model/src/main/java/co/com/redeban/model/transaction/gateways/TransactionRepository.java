package co.com.redeban.model.transaction.gateways;

import co.com.redeban.model.disbursementmessage.PayoutMessage;
import reactor.core.publisher.Mono;

public interface TransactionRepository {
    Mono<Void> save(PayoutMessage transaction);
}