package co.com.redeban.model.payout.gateways;

import co.com.redeban.model.payer.Payer;
import co.com.redeban.model.payout.Payout;

import reactor.core.publisher.Mono;

public interface PayoutRepository {
    Mono<Void> save(Payout payout, Payer payer, String disbursementId);
}
