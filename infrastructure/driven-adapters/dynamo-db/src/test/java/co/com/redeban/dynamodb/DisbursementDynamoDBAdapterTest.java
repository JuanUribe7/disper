package co.com.redeban.dynamodb;

import co.com.redeban.dynamodb.entity.DisbursementEntity;
import co.com.redeban.model.disbursement.Disbursement;
import co.com.redeban.model.disburser.Account;
import co.com.redeban.model.disburser.Contact;
import co.com.redeban.model.disburser.Disburser;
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
class DisbursementDynamoDBAdapterTest {

    @Mock
    private DynamoDbEnhancedAsyncClient enhancedAsyncClient;

    @Mock
    private DynamoDbAsyncTable<DisbursementEntity> dynamoDbAsyncTable;

    private DisbursementDynamoDBAdapter disbursementDynamoDBAdapter;

    @BeforeEach
    void setUp() {
        when(enhancedAsyncClient.table(anyString(), any(TableSchema.class))).thenReturn(dynamoDbAsyncTable);
        disbursementDynamoDBAdapter = new DisbursementDynamoDBAdapter(enhancedAsyncClient, "test-table");
    }

    @Test
    void shouldSaveDispersionSuccessfully() {
        Disbursement disbursement = getDisbursement();
        Disburser disburser = getDisburser();

        when(dynamoDbAsyncTable.putItem(any(DisbursementEntity.class)))
                .thenReturn(CompletableFuture.completedFuture(null));

        StepVerifier.create(disbursementDynamoDBAdapter.save(disbursement, disburser))
                .verifyComplete();

        ArgumentCaptor<DisbursementEntity> captor = ArgumentCaptor.forClass(DisbursementEntity.class);
        verify(dynamoDbAsyncTable).putItem(captor.capture());

        DisbursementEntity capturedEntity = captor.getValue();
        assertEquals(disbursement.getNit(), capturedEntity.getNit());
        assertEquals(disbursement.getTotalAmount(), capturedEntity.getTotalAmount());
    }

    @Test
    void shouldReturnErrorWhenSaveFails() {
        Disbursement disbursement = getDisbursement();
        Disburser disburser = getDisburser();
        RuntimeException exception = new RuntimeException("Error saving to DynamoDB");

        when(dynamoDbAsyncTable.putItem(any(DisbursementEntity.class)))
                .thenReturn(CompletableFuture.failedFuture(exception));

        StepVerifier.create(disbursementDynamoDBAdapter.save(disbursement, disburser))
                .expectErrorMatches(throwable -> 
                    throwable.equals(exception) || 
                    (throwable.getCause() != null && throwable.getCause().equals(exception)))
                .verify();
    }

    @Test
    void shouldMapToEntityCorrectly() {
        Disbursement disbursement = getDisbursement();
        Disburser disburser = getDisburser();

        DisbursementEntity entity = DisbursementDynamoDBAdapter.toEntity(disbursement, disburser);

        assertEquals(disbursement.getNit(), entity.getNit());
        assertEquals(disbursement.getOriginDateTime(), entity.getOriginDateTime());
        assertEquals(disbursement.getDispersionDateTime(), entity.getDispersionDateTime());
        assertEquals(disbursement.getCreatedAtDateTime(), entity.getCreatedAtDateTime());
        assertEquals(disbursement.getDispersionReference(), entity.getDispersionReference());
        assertEquals(disbursement.getRecipients().size(), entity.getSprintNumberOfTransactions());
        assertEquals(disbursement.getTotalAmount(), entity.getTotalAmount());
        assertEquals(disbursement.getOrigin(), entity.getOrigin());
        assertEquals(disbursement.getXForwardedFor(), entity.getxForwarderFor());

        assertEquals(disburser.getContact().getAddress(), entity.getDebtor().getAddress());
        assertEquals(disburser.getAccount().getCu(), entity.getAccount().getCu());
    }

    private Disbursement getDisbursement() {
        return Disbursement.builder()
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

    private Disburser getDisburser() {
        return Disburser.builder()
                .contact(Contact.builder().address("Some Address").build())
                .account(Account.builder().cu("CU-123").build())
                .build();
    }
}