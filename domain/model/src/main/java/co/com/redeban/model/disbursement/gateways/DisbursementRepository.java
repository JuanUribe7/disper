package co.com.redeban.model.disbursement.gateways;

import co.com.redeban.model.disbursement.Disbursement;
import co.com.redeban.model.disburser.Disburser;
import reactor.core.publisher.Mono;

public interface DisbursementRepository {
    Mono<Void> save(Disbursement disbursement, Disburser disburser);
}
