package co.com.redeban.cache.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CachePropertiesTest {

  @Test
  void shouldCreateCachePropertiesWithCorrectValues() {
    Long expirationTime = 30L;
    Long maximumSize = 30000L;

    CacheProperties properties = new CacheProperties(expirationTime, maximumSize);

    assertEquals(expirationTime, properties.expirationTime());
    assertEquals(maximumSize, properties.maximumSize());
  }
}