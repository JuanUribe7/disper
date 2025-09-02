package co.com.redeban.model.disbursementmessage.gateways;

import co.com.redeban.model.disbursementmessage.PayoutMessage;
import reactor.core.publisher.Mono;

public interface PayoutMessageSender {
  Mono<String> send(PayoutMessage payoutMessage);
}
