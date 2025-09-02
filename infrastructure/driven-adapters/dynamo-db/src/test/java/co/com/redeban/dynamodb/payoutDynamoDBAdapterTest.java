package co.com.redeban.dynamodb;

import co.com.redeban.dynamodb.entity.DisbursementEntity;
import co.com.redeban.model.payer.Payer;
import co.com.redeban.model.payout.Payout;
import co.com.redeban.model.payer.Account;
import co.com.redeban.model.payer.Contact;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.test.StepVerifier;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbAsyncTable;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedAsyncClient;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class payoutDynamoDBAdapterTest {

    @Mock
    private DynamoDbEnhancedAsyncClient enhancedAsyncClient;

    @Mock
    private DynamoDbAsyncTable<DisbursementEntity> dynamoDbAsyncTable;

    private PayoutDynamoDBAdapter payoutDynamoDBAdapter;

    @BeforeEach
    void setUp() {
        when(enhancedAsyncClient.table(anyString(), any(TableSchema.class))).thenReturn(dynamoDbAsyncTable);
        payoutDynamoDBAdapter = new PayoutDynamoDBAdapter(enhancedAsyncClient, "test-table");
    }

    @Test
    void shouldSaveDispersionSuccessfully() {
        Payout payout = getDisbursement();
        Payer Payer = getPayer();

        when(dynamoDbAsyncTable.putItem(any(DisbursementEntity.class)))
                .thenReturn(CompletableFuture.completedFuture(null));

        StepVerifier.create(payoutDynamoDBAdapter.save(payout, Payer, "TEST-DISB-123"))
                .verifyComplete();

        ArgumentCaptor<DisbursementEntity> captor = ArgumentCaptor.forClass(DisbursementEntity.class);
        verify(dynamoDbAsyncTable).putItem(captor.capture());

        DisbursementEntity capturedEntity = captor.getValue();
        assertEquals(payout.getNit(), capturedEntity.getNit());
        assertEquals(payout.getTotalAmount(), capturedEntity.getTotalAmount());
    }

    @Test
    void shouldReturnErrorWhenSaveFails() {
        Payout payout = getDisbursement();
        Payer Payer = getPayer();
        RuntimeException exception = new RuntimeException("Error saving to DynamoDB");

        when(dynamoDbAsyncTable.putItem(any(DisbursementEntity.class)))
                .thenReturn(CompletableFuture.failedFuture(exception));

        StepVerifier.create(payoutDynamoDBAdapter.save(payout, Payer, "TEST-DISB-456"))
                .expectErrorMatches(throwable -> 
                    throwable.equals(exception) || 
                    (throwable.getCause() != null && throwable.getCause().equals(exception)))
                .verify();
    }

    @Test
    void shouldMapToEntityCorrectly() {
        Payout payout = getDisbursement();
        Payer Payer = getPayer();

        DisbursementEntity entity = PayoutDynamoDBAdapter.toEntity(payout, Payer, "TEST-DISB-789");

        assertEquals(payout.getNit(), entity.getNit());
        assertEquals(payout.getOriginDateTime(), entity.getOriginDateTime());
        assertEquals(payout.getDispersionDateTime(), entity.getDispersionDateTime());
        assertEquals(payout.getCreatedAtDateTime(), entity.getCreatedAtDateTime());
        assertEquals(payout.getDispersionReference(), entity.getDispersionReference());
        assertEquals(payout.getRecipients().size(), entity.getSprintNumberOfTransactions());
        assertEquals(payout.getTotalAmount(), entity.getTotalAmount());
        assertEquals(payout.getOrigin(), entity.getOrigin());
        assertEquals(payout.getXForwardedFor(), entity.getxForwarderFor());

        assertEquals(Payer.getContact().getAddress(), entity.getDebtor().getAddress());
        assertEquals(Payer.getAccount().getCu(), entity.getAccount().getCu());
    }

    private Payout getDisbursement() {
        return Payout.builder()
                .nit("123456789")
                .totalAmount(BigDecimal.valueOf(1000))
                .recipients(Collections.emptyList())
                .originDateTime("2023-01-01T12:00:00Z")
                .dispersionDateTime("2023-01-01T12:00:00Z")
                .createdAtDateTime("2023-01-01T12:00:00Z")
                .dispersionReference("ref-123")
                .origin("origin-app")
                .xForwardedFor("127.0.0.1")
                .build();
    }

    private Payer getPayer() {
        return Payer.builder()
                .contact(Contact.builder().address("Some Address").build())
                .account(Account.builder().cu("CU-123").build())
                .build();
    }
}