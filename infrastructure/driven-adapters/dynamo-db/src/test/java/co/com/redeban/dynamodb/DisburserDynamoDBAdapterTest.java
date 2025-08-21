package co.com.redeban.dynamodb;

import co.com.redeban.dynamodb.entity.*;
import co.com.redeban.model.disburser.Disburser;
import co.com.redeban.model.disburser.Contact;
import co.com.redeban.model.disburser.Account;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbAsyncTable;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedAsyncClient;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.Page;
import software.amazon.awssdk.enhanced.dynamodb.model.PagePublisher;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryEnhancedRequest;

import java.util.Collections;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class DisburserDynamoDBAdapterTest {

  @Mock
  private DynamoDbEnhancedAsyncClient client;

  @Mock
  private DynamoDbAsyncTable<DisburserNameEntity> nameTable;

  @Mock
  private DynamoDbAsyncTable<DisburserDigitalTokenEntity> tokenTable;

  private DisburserDynamoDBAdapter adapter;
  private ContactEntity contactEntity;
  private WebhookEntity webhookEntity;
  private AccountEntity accountEntity;
  private LimitsEntity limitsEntity;
  private DisburserNameEntity nameEntity;
  private DisburserDigitalTokenEntity digitalTokenEntity;
  private final String tableName = "test-table";

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
    when(client.table(eq(tableName), any(TableSchema.class))).thenReturn(nameTable).thenReturn(tokenTable);
    adapter = new DisburserDynamoDBAdapter(client, tableName);

    contactEntity = new ContactEntity("test-address", "test-postalCode", "test-daneCode",
                                      "test-townName", "test-country", "test-mobileNumber",
                                      "test@test.com");
    webhookEntity = new WebhookEntity("test-apiKey", "test-cert", "test-key", "test-url");
    accountEntity = new AccountEntity("test-cu", "test-fiid", "CAHO", "987654321", "2025-08-01");
    limitsEntity = new LimitsEntity(100, 500, 100, 50);
    nameEntity = new DisburserNameEntity("test-nit", "name#Test Name", contactEntity, true, webhookEntity);
    digitalTokenEntity = new DisburserDigitalTokenEntity("test-nit", "digital-token#test-token", accountEntity, true, limitsEntity);
  }

  @Test
  void findByNitAndDigitalToken_Success() {
    String nit = "test-nit";
    String token = "test-token";

    Page<DisburserNameEntity> namePage = mock(Page.class);
    when(namePage.items()).thenReturn(Collections.singletonList(nameEntity));
    when(nameTable.query(any(Consumer.class))).thenReturn(createPagePublisher(namePage));

    when(tokenTable.getItem(any(Key.class)))
        .thenReturn(CompletableFuture.completedFuture(digitalTokenEntity));

    StepVerifier.create(adapter.findByNitAndDigitalToken(nit, token))
                .expectNextMatches(disburser ->
                                       disburser != null &&
                                           disburser.getNit().equals(nit) &&
                                           disburser.getDigitalToken().equals(token) &&
                                           disburser.getName().equals("Test Name") &&
                                           disburser.getIsActive()
                )
                .verifyComplete();
  }

  @Test
  void findByNitAndDigitalToken_NameNotFound() {
    String nit = "test-nit";
    String token = "test-token";

    Page<DisburserNameEntity> emptyPage = mock(Page.class);
    when(emptyPage.items()).thenReturn(Collections.emptyList());
    when(nameTable.query(any(Consumer.class))).thenReturn(createPagePublisher(emptyPage));

    when(tokenTable.getItem(any(Key.class)))
        .thenReturn(CompletableFuture.completedFuture(digitalTokenEntity));

    StepVerifier.create(adapter.findByNitAndDigitalToken(nit, token))
                .verifyComplete();
  }

  @Test
  void findByNitAndDigitalToken_TokenNotFound() {
    String nit = "test-nit";
    String token = "test-token";

    DisburserNameEntity nameEntity = new DisburserNameEntity();
    nameEntity.setNit(nit);
    nameEntity.setType("name#Test Name");
    nameEntity.setIsActive(true);

    Page<DisburserNameEntity> namePage = mock(Page.class);
    when(namePage.items()).thenReturn(Collections.singletonList(nameEntity));
    when(nameTable.query(any(Consumer.class))).thenReturn(createPagePublisher(namePage));

    when(tokenTable.getItem(any(Key.class)))
        .thenReturn(CompletableFuture.completedFuture(null));

    StepVerifier.create(adapter.findByNitAndDigitalToken(nit, token))
                .verifyComplete();
  }

  @Test
  void findByNitAndDigitalToken_QueryError() {
    String nit = "test-nit";
    String token = "test-token";

    when(nameTable.query(any(Consumer.class))).thenReturn(createErrorPagePublisher(new RuntimeException("DB error")));
    when(tokenTable.getItem(any(Key.class))).thenReturn(CompletableFuture.completedFuture(digitalTokenEntity));

    StepVerifier.create(adapter.findByNitAndDigitalToken(nit, token))
                .verifyError(RuntimeException.class);
  }

  @Test
  void findByNitAndDigitalToken_GetItemError() {
    String nit = "test-nit";
    String token = "test-token";

    Page<DisburserNameEntity> namePage = mock(Page.class);
    when(namePage.items()).thenReturn(Collections.singletonList(nameEntity));
    when(nameTable.query(any(Consumer.class))).thenReturn(createPagePublisher(namePage));

    when(tokenTable.getItem(any(Key.class)))
        .thenReturn(CompletableFuture.failedFuture(new RuntimeException("Token error")));

    StepVerifier.create(adapter.findByNitAndDigitalToken(nit, token))
                .verifyError(RuntimeException.class);
  }

  @Test
  void findByNitAndDigitalToken_InactiveEntities() {
    String nit = "test-nit";
    String token = "test-token";

    DisburserNameEntity nameEntity = new DisburserNameEntity();
    nameEntity.setNit(nit);
    nameEntity.setType("name#Test Name");
    nameEntity.setIsActive(false);

    Page<DisburserNameEntity> namePage = mock(Page.class);
    when(namePage.items()).thenReturn(Collections.singletonList(nameEntity));
    when(nameTable.query(any(Consumer.class))).thenReturn(createPagePublisher(namePage));

    when(tokenTable.getItem(any(Key.class)))
        .thenReturn(CompletableFuture.completedFuture(digitalTokenEntity));

    StepVerifier.create(adapter.findByNitAndDigitalToken(nit, token))
                .expectNextMatches(disburser ->
                                       disburser != null && !disburser.getIsActive()
                )
                .verifyComplete();
  }

  private <T> PagePublisher<T> createPagePublisher(Page<T> page) {
    return subscriber -> subscriber.onSubscribe(new Subscription() {
      @Override
      public void request(long n) {
        if (n > 0) {
          subscriber.onNext(page);
          subscriber.onComplete();
        }
      }

      @Override
      public void cancel() {
        // No-op for testing
      }
    });
  }

  private <T> PagePublisher<T> createErrorPagePublisher(Throwable error) {
    return subscriber -> subscriber.onSubscribe(new Subscription() {
      @Override
      public void request(long n) {
        if (n > 0) {
          subscriber.onError(error);
        }
      }

      @Override
      public void cancel() {
        // No-op for testing
      }
    });
  }
}