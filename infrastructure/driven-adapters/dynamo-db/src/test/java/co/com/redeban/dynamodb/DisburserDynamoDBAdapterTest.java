package co.com.redeban.dynamodb;

import co.com.redeban.dynamodb.entity.DisburserEntity;
import co.com.redeban.model.disburser.Disburser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.reactivecommons.utils.ObjectMapper;
import org.reactivestreams.Subscription;
import reactor.test.StepVerifier;
import software.amazon.awssdk.core.async.SdkPublisher;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbAsyncIndex;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbAsyncTable;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedAsyncClient;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.Page;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryEnhancedRequest;

import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class DisburserDynamoDBAdapterTest {

  @Mock
  private DynamoDbEnhancedAsyncClient dynamoDbEnhancedAsyncClient;

  @Mock
  private ObjectMapper mapper;

  @Mock
  private DynamoDbAsyncTable<DisburserEntity> disbursersTable;

  @Mock
  private DynamoDbAsyncIndex<DisburserEntity> disbursersIndex;

  private DisburserDynamoDBAdapter disburserDynamoDBAdapter;

  private Disburser model;
  private DisburserEntity modelEntity;

  private final String tableName = "testTable";
  private final String indexName = "testIndex";

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
    when(dynamoDbEnhancedAsyncClient.table(eq(tableName), any(TableSchema.class))).thenReturn(disbursersTable);
    when(disbursersTable.index(indexName)).thenReturn(disbursersIndex);

    model = mock(Disburser.class);
    modelEntity = mock(DisburserEntity.class);
    when(mapper.map(any(DisburserEntity.class), eq(Disburser.class))).thenReturn(model);

    disburserDynamoDBAdapter = new DisburserDynamoDBAdapter(dynamoDbEnhancedAsyncClient, mapper, tableName, indexName);
  }

  @Test
  void findByKey_shouldReturnDisburserWhenFound() {
    String testKey = "test-key";
    List<DisburserEntity> entityList = Collections.singletonList(modelEntity);
    Page<DisburserEntity> pageWithItems = mock(Page.class);
    when(pageWithItems.items()).thenReturn(entityList);

    SdkPublisher<Page<DisburserEntity>> mockPublisher = subscriber -> {
      subscriber.onSubscribe(new Subscription() {
        @Override
        public void request(long n) {
          if (n > 0) {
            subscriber.onNext(pageWithItems);
            subscriber.onComplete();
          }
        }

        @Override
        public void cancel() {
          // No-op for testing
        }
      });
    };

    when(disbursersIndex.query(any(QueryEnhancedRequest.class))).thenReturn(mockPublisher);

    StepVerifier.create(disburserDynamoDBAdapter.findByKey(testKey))
                .expectNext(model)
                .verifyComplete();

    verify(mapper).map(modelEntity, Disburser.class);
  }

  @Test
  void findByKey_shouldReturnEmptyWhenNotFound() {
    String testKey = "nonExistentKey";
    Page<DisburserEntity> emptyPage = mock(Page.class);
    when(emptyPage.items()).thenReturn(Collections.emptyList());

    SdkPublisher<Page<DisburserEntity>> mockPublisher = subscriber -> {
      subscriber.onSubscribe(new Subscription() {
        @Override
        public void request(long n) {
          if (n > 0) {
            subscriber.onNext(emptyPage);
            subscriber.onComplete();
          }
        }

        @Override
        public void cancel() {
          // No-op for testing
        }
      });
    };

    when(disbursersIndex.query(any(QueryEnhancedRequest.class))).thenReturn(mockPublisher);

    StepVerifier.create(disburserDynamoDBAdapter.findByKey(testKey))
                .expectNextCount(0)
                .verifyComplete();

    verify(mapper, never()).map(modelEntity, Disburser.class);
  }

  @Test
  void findByKey_shouldHandleExceptions() {
    RuntimeException testException = new RuntimeException("DynamoDB query error");

    SdkPublisher<Page<DisburserEntity>> errorPublisher = subscriber -> {
      subscriber.onSubscribe(new Subscription() {
        @Override
        public void request(long n) {
          if (n > 0) {
            subscriber.onError(testException);
          }
        }

        @Override
        public void cancel() {
          // No-op for testing
        }
      });
    };

    when(disbursersIndex.query(any(QueryEnhancedRequest.class))).thenReturn(errorPublisher);

    StepVerifier.create(disburserDynamoDBAdapter.findByKey("test-key"))
                .expectErrorMatches(error ->
                                        error instanceof RuntimeException &&
                                            error.getMessage().equals("DynamoDB query error"))
                .verify();

    verify(mapper, never()).map(modelEntity, Disburser.class);
  }
}