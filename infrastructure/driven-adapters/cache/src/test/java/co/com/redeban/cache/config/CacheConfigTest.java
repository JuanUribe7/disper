package co.com.redeban.cache.config;

import co.com.redeban.model.disburser.Disburser;
import com.github.benmanes.caffeine.cache.Cache;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CacheConfigTest {

  @Test
  void shouldCreateCacheWithCorrectProperties() {
    CacheConfig cacheConfig = new CacheConfig();
    Long expirationTime = 3600L;
    Long maximumSize = 1000L;
    CacheProperties cacheProperties = new CacheProperties(expirationTime, maximumSize);

    Cache<String, Disburser> cache = cacheConfig.disburserCache(cacheProperties);

    assertNotNull(cache);
  }
}