package co.com.redeban.dynamodb.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;

class WebhookEntityTest {

  private final String apiKey = "test-apiKey";
  private final String cert = "test-cert";
  private final String key = "test-key";
  private final String url = "test-url";

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
  }

  @Test
  void shouldCreateInstanceAndValidateFullArgsConstructor() {
    WebhookEntity entity = new WebhookEntity(apiKey, cert, key, url);

    assertEquals(apiKey, entity.getApiKey());
    assertEquals(cert, entity.getCert());
    assertEquals(key, entity.getKey());
    assertEquals(url, entity.getUrl());
  }

  @Test
  void shouldCreateInstanceAndValidateEmptyConstructor() {
    WebhookEntity entity = new WebhookEntity();

    assertNull(entity.getApiKey());
    assertNull(entity.getCert());
    assertNull(entity.getKey());
    assertNull(entity.getUrl());
  }

  @Test
  void shouldCreateInstanceUsingSetters() {
    WebhookEntity entity = new WebhookEntity();
    entity.setApiKey(apiKey);
    entity.setCert(cert);
    entity.setKey(key);
    entity.setUrl(url);

    assertEquals(apiKey, entity.getApiKey());
    assertEquals(cert, entity.getCert());
    assertEquals(key, entity.getKey());
    assertEquals(url, entity.getUrl());
  }
}
