package co.com.redeban.cache;


import co.com.redeban.model.payer.Payer;
import com.github.benmanes.caffeine.cache.Cache;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CachePayerServiceTest {

  @Mock
  private Cache<String, Payer> cache;

  @InjectMocks
  private CachePayerService cachePayerService;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
  }

  @Test
  void shouldReturnEmptyWhenKeyNotInCache() {
    String key = "nonExistentKey";
    when(cache.getIfPresent(key)).thenReturn(null);

    Optional<Payer> result = cachePayerService.get(key);

    assertTrue(result.isEmpty());
    verify(cache).getIfPresent(key);
  }

  @Test
  void shouldReturnPayerWhenKeyInCache() {
    String key = "existingKey";
    Payer payer = mock(Payer.class);
    when(cache.getIfPresent(key)).thenReturn(payer);

    Optional<Payer> result = cachePayerService.get(key);

    assertTrue(result.isPresent());
    assertEquals(payer, result.get());
    verify(cache).getIfPresent(key);
  }

  @Test
  void shouldPutPayerInCache() {
    String key = "key";
    Payer payer = mock(Payer.class);

    cachePayerService.put(key, payer);

    verify(cache).put(key, payer);
  }

}