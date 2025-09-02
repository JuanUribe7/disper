package co.com.redeban.model.cache;


import co.com.redeban.model.payer.Payer;

import java.util.Optional;

public interface CacheGateway {
  Optional<Payer> get(String digitalToken);
  void put(String digitalToken, Payer payer);
}
