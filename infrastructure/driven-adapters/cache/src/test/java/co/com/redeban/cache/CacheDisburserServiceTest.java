package co.com.redeban.cache;

import co.com.redeban.model.disburser.Disburser;
import com.github.benmanes.caffeine.cache.Cache;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CacheDisburserServiceTest {

  @Mock
  private Cache<String, Disburser> cache;

  @InjectMocks
  private CacheDisburserService cacheDisburserService;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
  }

  @Test
  void shouldReturnEmptyWhenKeyNotInCache() {
    String key = "nonExistentKey";
    when(cache.getIfPresent(key)).thenReturn(null);

    Optional<Disburser> result = cacheDisburserService.get(key);

    assertTrue(result.isEmpty());
    verify(cache).getIfPresent(key);
  }

  @Test
  void shouldReturnDisburserWhenKeyInCache() {
    String key = "existingKey";
    Disburser disburser = mock(Disburser.class);
    when(cache.getIfPresent(key)).thenReturn(disburser);

    Optional<Disburser> result = cacheDisburserService.get(key);

    assertTrue(result.isPresent());
    assertEquals(disburser, result.get());
    verify(cache).getIfPresent(key);
  }

  @Test
  void shouldPutDisburserInCache() {
    String key = "key";
    Disburser disburser = mock(Disburser.class);

    cacheDisburserService.put(key, disburser);

    verify(cache).put(key, disburser);
  }

}