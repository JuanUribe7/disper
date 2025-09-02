package co.com.redeban.cache;

import co.com.redeban.model.cache.CacheGateway;
import co.com.redeban.model.payer.Payer;
import com.github.benmanes.caffeine.cache.Cache;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CachePayerService implements CacheGateway {
  private final Cache<String, Payer> cache;

  @Override
  public Optional<Payer> get(String digitalToken) {
    return Optional.ofNullable(cache.getIfPresent(digitalToken));
  }

  @Override
  public void put(String digitalToken, Payer payer) {
    cache.put(digitalToken, payer);
  }
}
