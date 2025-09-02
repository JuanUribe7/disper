package co.com.redeban.model.payer.gateways;


import co.com.redeban.model.payer.Payer;
import reactor.core.publisher.Mono;

public interface PayerRepository {
  Mono<Payer> findByNitAndDigitalToken(String nit, String digitalToken);
}
