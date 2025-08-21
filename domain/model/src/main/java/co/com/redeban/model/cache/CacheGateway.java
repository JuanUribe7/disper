package co.com.redeban.model.cache;

import co.com.redeban.model.disburser.Disburser;

import java.util.Optional;

public interface CacheGateway {
  Optional<Disburser> get(String digitalToken);
  void put(String digitalToken, Disburser disburser);
}
