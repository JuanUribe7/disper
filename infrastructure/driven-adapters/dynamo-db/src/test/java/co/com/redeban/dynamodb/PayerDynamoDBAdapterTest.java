package co.com.redeban.dynamodb;

import co.com.redeban.dynamodb.entity.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.reactivestreams.Subscription;
import reactor.test.StepVerifier;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbAsyncTable;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedAsyncClient;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.Page;
import software.amazon.awssdk.enhanced.dynamodb.model.PagePublisher;

import java.util.Collections;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class PayerDynamoDBAdapterTest {

  @Mock
  private DynamoDbEnhancedAsyncClient client;

  @Mock
  private DynamoDbAsyncTable<PayerNameEntity> nameTable;

  @Mock
  private DynamoDbAsyncTable<PayerDigitalTokenEntity> tokenTable;

  private PayerDynamoDBAdapter adapter;
  private ContactEntity contactEntity;
  private WebhookEntity webhookEntity;
  private AccountEntity accountEntity;
  private LimitsEntity limitsEntity;
  private PayerNameEntity nameEntity;
  private PayerDigitalTokenEntity digitalTokenEntity;
  private final String tableName = "test-table";

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
    when(client.table(eq(tableName), any(TableSchema.class))).thenReturn(nameTable).thenReturn(tokenTable);
    adapter = new PayerDynamoDBAdapter(client, tableName);

    contactEntity = new ContactEntity("test-address", "test-postalCode", "test-daneCode",
                                      "test-townName", "test-country", "test-mobileNumber",
                                      "test@test.com");
    webhookEntity = new WebhookEntity("test-apiKey", "test-cert", "test-key", "test-url");
    accountEntity = new AccountEntity("test-cu", "test-fiid", "CAHO", "987654321", "2025-08-01");
    limitsEntity = new LimitsEntity(100, 500, 100, 50);
    nameEntity = new PayerNameEntity("test-nit", "name#Test Name", contactEntity, true, webhookEntity);
    digitalTokenEntity = new PayerDigitalTokenEntity("test-nit", "digital-token#test-token", accountEntity, true, limitsEntity);
  }

  @Test
  void findByNitAndDigitalToken_Success() {
    String nit = "test-nit";
    String token = "test-token";

    Page<PayerNameEntity> namePage = mock(Page.class);
    when(namePage.items()).thenReturn(Collections.singletonList(nameEntity));
    when(nameTable.query(any(Consumer.class))).thenReturn(createPagePublisher(namePage));

    when(tokenTable.getItem(any(Key.class)))
        .thenReturn(CompletableFuture.completedFuture(digitalTokenEntity));

    StepVerifier.create(adapter.findByNitAndDigitalToken(nit, token))
                .expectNextMatches(Payer ->
                                       Payer != null &&
                                           Payer.getNit().equals(nit) &&
                                           Payer.getDigitalToken().equals(token) &&
                                           Payer.getName().equals("Test Name") &&
                                           Payer.getIsActive()
                )
                .verifyComplete();
  }

  @Test
  void findByNitAndDigitalToken_NameNotFound() {
    String nit = "test-nit";
    String token = "test-token";

    Page<PayerNameEntity> emptyPage = mock(Page.class);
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

    PayerNameEntity nameEntity = new PayerNameEntity();
    nameEntity.setNit(nit);
    nameEntity.setType("name#Test Name");
    nameEntity.setIsActive(true);

    Page<PayerNameEntity> namePage = mock(Page.class);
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

    Page<PayerNameEntity> namePage = mock(Page.class);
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

    PayerNameEntity nameEntity = new PayerNameEntity();
    nameEntity.setNit(nit);
    nameEntity.setType("name#Test Name");
    nameEntity.setIsActive(false);

    Page<PayerNameEntity> namePage = mock(Page.class);
    when(namePage.items()).thenReturn(Collections.singletonList(nameEntity));
    when(nameTable.query(any(Consumer.class))).thenReturn(createPagePublisher(namePage));

    when(tokenTable.getItem(any(Key.class)))
        .thenReturn(CompletableFuture.completedFuture(digitalTokenEntity));

    StepVerifier.create(adapter.findByNitAndDigitalToken(nit, token))
                .expectNextMatches(Payer ->
                                       Payer != null && !Payer.getIsActive()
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