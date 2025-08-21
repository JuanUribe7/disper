package co.com.redeban.cache.config;

import co.com.redeban.model.disburser.Disburser;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

@Configuration
public class CacheConfig {

  @Bean
  public Cache<String, Disburser> disburserCache(CacheProperties cacheProperties) {
    return Caffeine.newBuilder()
        .expireAfterWrite(cacheProperties.expirationTime(), TimeUnit.SECONDS)
        .maximumSize(cacheProperties.maximumSize())
        .build();
  }
}
