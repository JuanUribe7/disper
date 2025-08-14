package co.com.redeban.dynamodb.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedAsyncClient;
import software.amazon.awssdk.metrics.MetricPublisher;
import software.amazon.awssdk.services.dynamodb.DynamoDbAsyncClient;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class DynamoDBConfigTest {

  @Mock
  private MetricPublisher publisher;
  @Mock
  private DynamoDbAsyncClient dynamoDbAsyncClient;

  private final DynamoDBConfig dynamoDBConfig = new DynamoDBConfig();

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
  }

  @Test
  void testAmazonDynamoDB() {

    DynamoDbAsyncClient result = dynamoDBConfig.amazonDynamoDB(
        "http://aws.dynamo.test",
        "region",
        publisher);

    assertNotNull(result);
  }

  @Test
  void testAmazonDynamoDBAsync() {

    DynamoDbAsyncClient result = dynamoDBConfig.amazonDynamoDBAsync(
        publisher,
        "region");

    assertNotNull(result);
  }


  @Test
  void testGetDynamoDbEnhancedAsyncClient() {
    DynamoDbEnhancedAsyncClient result = dynamoDBConfig.getDynamoDbEnhancedAsyncClient(dynamoDbAsyncClient);

    assertNotNull(result);
  }
}
