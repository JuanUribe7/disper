package co.com.redeban.sqs.sender.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import software.amazon.awssdk.metrics.MetricPublisher;
import software.amazon.awssdk.services.sqs.SqsAsyncClient;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SQSSenderConfigTest {

  @Mock
  private MetricPublisher publisher;

  @Mock
  private SQSSenderProperties properties;

  @InjectMocks
  private SQSSenderConfig sqsSenderConfig;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
  }

  @Test
  void shouldCreateSqsAsyncClientWithCorrectProperties() {
    when(properties.region()).thenReturn("us-east-1");
    when(properties.endpoint()).thenReturn(null);

    SqsAsyncClient client = sqsSenderConfig.configSqs(properties, publisher);

    assertNotNull(client);
    verify(properties).region();
  }

  @Test
  void shouldCreateSqsAsyncClientWithCorrectPropertiesAndCustomEndpoint() {
    when(properties.region()).thenReturn("us-east-1");
    when(properties.endpoint()).thenReturn("http://localhost:4566");

    SqsAsyncClient client = sqsSenderConfig.configSqs(properties, publisher);

    assertNotNull(client);
    verify(properties).region();
    verify(properties, times(2)).endpoint();
  }

}