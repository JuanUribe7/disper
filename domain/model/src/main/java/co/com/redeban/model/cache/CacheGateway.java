package co.com.redeban.model.cache;

import co.com.redeban.model.disburser.Disburser;

import java.util.Optional;

public interface CacheGateway {
  Optional<Disburser> get(String key);
  void put(String key, Disburser disburser);
}
