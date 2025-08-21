package co.com.redeban.model.disbursementmessage.gateways;

import co.com.redeban.model.disbursementmessage.DisbursementMessage;
import reactor.core.publisher.Mono;

public interface DisbursementMessageSender {
  Mono<String> send(DisbursementMessage disbursementMessage);
}
