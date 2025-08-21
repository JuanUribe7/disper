package co.com.redeban.cache;

import co.com.redeban.model.cache.CacheGateway;
import co.com.redeban.model.disburser.Disburser;
import com.github.benmanes.caffeine.cache.Cache;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CacheDisburserService implements CacheGateway {
  private final Cache<String, Disburser> cache;

  @Override
  public Optional<Disburser> get(String digitalToken) {
    return Optional.ofNullable(cache.getIfPresent(digitalToken));
  }

  @Override
  public void put(String digitalToken, Disburser disburser) {
    cache.put(digitalToken, disburser);
  }
}
