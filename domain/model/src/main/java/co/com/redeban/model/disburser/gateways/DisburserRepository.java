package co.com.redeban.model.disburser.gateways;

import co.com.redeban.model.disburser.Disburser;
import reactor.core.publisher.Mono;

public interface DisburserRepository {
  Mono<Disburser> findByNitAndDigitalToken(String nit, String digitalToken);
}
