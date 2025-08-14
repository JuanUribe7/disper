package co.com.redeban.dynamodb.helper;

import co.com.redeban.dynamodb.entity.DisburserEntity;
import co.com.redeban.model.disburser.Disburser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.reactivecommons.utils.ObjectMapper;
import reactor.test.StepVerifier;
import software.amazon.awssdk.core.async.SdkPublisher;
import software.amazon.awssdk.enhanced.dynamodb.*;

import software.amazon.awssdk.enhanced.dynamodb.model.Page;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryEnhancedRequest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TemplateAdapterOperationsTest {

  @Mock
  private DynamoDbEnhancedAsyncClient dynamoDbEnhancedAsyncClient;

  @Mock
  private ObjectMapper mapper;

  @Mock
  private DynamoDbAsyncTable<DisburserEntity> disbursersTable;

  @Mock
  private DynamoDbAsyncIndex<DisburserEntity> disbursersIndex;

  private Disburser model;
  private DisburserEntity modelEntity;

  private static class TestTemplateAdapter extends TemplateAdapterOperations<Disburser, String, DisburserEntity> {
    public TestTemplateAdapter(DynamoDbEnhancedAsyncClient client, ObjectMapper mapper, String tableName, String... index) {
      super(client, mapper, entity -> mapper.map(entity, Disburser.class), tableName, index);
    }
  }

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);

    when(dynamoDbEnhancedAsyncClient.table(eq("testTable"), any(TableSchema.class))).thenReturn(disbursersTable);
    model = mock(Disburser.class);
    modelEntity = mock(DisburserEntity.class);
    when(mapper.map(any(DisburserEntity.class), eq(Disburser.class))).thenReturn(model);
    when(mapper.map(any(Disburser.class), eq(DisburserEntity.class))).thenReturn(modelEntity);
  }

  @Test
  void shouldCreateAdapterSuccessfully() {
    TestTemplateAdapter adapter = new TestTemplateAdapter(dynamoDbEnhancedAsyncClient, mapper, "testTable", "testIndex");
    assertNotNull(adapter);
  }

  @Test
  void shouldQueryByIndexWithProvidedIndex() {
    TestTemplateAdapter adapter = new TestTemplateAdapter(dynamoDbEnhancedAsyncClient, mapper, "testTable", "testIndex");
    when(disbursersTable.index("customIndex")).thenReturn(disbursersIndex);

    Page<DisburserEntity> page = mock(Page.class);
    when(page.items()).thenReturn(List.of(modelEntity));

    SdkPublisher<Page<DisburserEntity>> pagePublisher = createSdkPublisher(page);
    when(disbursersIndex.query(any(QueryEnhancedRequest.class))).thenReturn(pagePublisher);

    QueryEnhancedRequest request = QueryEnhancedRequest.builder().build();
    StepVerifier.create(adapter.queryByIndex(request, "customIndex"))
                .expectNextMatches(result -> result.size() == 1 && result.get(0) == model)
                .verifyComplete();
  }

  @Test
  void shouldQueryByIndexWithDefaultIndex() {
    TestTemplateAdapter adapter = new TestTemplateAdapter(dynamoDbEnhancedAsyncClient, mapper, "testTable", "testIndex");
    when(disbursersTable.index("testIndex")).thenReturn(disbursersIndex);

    Page<DisburserEntity> page = mock(Page.class);
    when(page.items()).thenReturn(List.of(modelEntity));

    SdkPublisher<Page<DisburserEntity>> pagePublisher = createSdkPublisher(page);
    when(disbursersIndex.query(any(QueryEnhancedRequest.class))).thenReturn(pagePublisher);

    QueryEnhancedRequest request = QueryEnhancedRequest.builder().build();
    StepVerifier.create(adapter.queryByIndex(request, "testIndex"))
                .expectNextMatches(result -> result.size() == 1 && result.get(0) == model)
                .verifyComplete();
  }

  @Test
  void shouldMapEntityToModel() {
    TestTemplateAdapter adapter = new TestTemplateAdapter(dynamoDbEnhancedAsyncClient, mapper, "testTable");

    Disburser result = adapter.toModel(modelEntity);
    assertEquals(model, result);
  }

  @Test
  void shouldReturnNullWhenEntityIsNull() {
    TestTemplateAdapter adapter = new TestTemplateAdapter(dynamoDbEnhancedAsyncClient, mapper, "testTable");

    Disburser result = adapter.toModel(null);
    assertNull(result);
  }

  @Test
  void shouldMapModelToEntity() {
    TestTemplateAdapter adapter = new TestTemplateAdapter(dynamoDbEnhancedAsyncClient, mapper, "testTable");

    DisburserEntity result = adapter.toEntity(model);
    assertEquals(modelEntity, result);
  }

  private <T> SdkPublisher<T> createSdkPublisher(T item) {
    return SdkPublisher.adapt(subscriber -> {
      subscriber.onSubscribe(mock(org.reactivestreams.Subscription.class));
      subscriber.onNext(item);
      subscriber.onComplete();
    });
  }

}