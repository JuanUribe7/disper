package co.com.redeban.cache.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "cache")
public record CacheProperties(
    Long expirationTime,
    Long maximumSize) {
}
