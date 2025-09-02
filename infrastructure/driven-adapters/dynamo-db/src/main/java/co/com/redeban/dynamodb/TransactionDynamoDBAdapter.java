package co.com.redeban.dynamodb;

import co.com.redeban.dynamodb.entity.TransactionEntity;
import co.com.redeban.dynamodb.mapper.CreditorMapper;
import co.com.redeban.model.disbursementmessage.PayoutMessage;
import co.com.redeban.model.transaction.gateways.TransactionRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedAsyncClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbAsyncTable;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import java.time.LocalDateTime;

@Repository
public class TransactionDynamoDBAdapter implements TransactionRepository {

    private final DynamoDbAsyncTable<TransactionEntity> transactionTable;

    public TransactionDynamoDBAdapter(DynamoDbEnhancedAsyncClient connectionFactory,
                                      @Value("${aws.dynamodb.transactionsTableName}") String tableName) {
        this.transactionTable = connectionFactory.table(tableName, TableSchema.fromBean(TransactionEntity.class));
    }

    @Override
    public Mono<Void> save(PayoutMessage transaction) {
        TransactionEntity entity = toEntity(transaction);
        return Mono.fromFuture(transactionTable.putItem(entity))
                .then();
    }

    private static TransactionEntity toEntity(PayoutMessage message) {
        TransactionEntity entity = new TransactionEntity();
        entity.setRequestId(message.getRequestId());
        entity.setTransactionId(message.getTransactionId());
        entity.setOriginDateTime(message.getOriginDateTime());
        entity.setDispersionDateTime(message.getDispersionDateTime());
        entity.setCreatedAtDateTime(message.getCreatedAtDateTime());
        entity.setDispersionReference(message.getDispersionReference());

        // Extract NIT from debtor
        if (message.getDebtor() != null) {
            entity.setNit(message.getDebtor().getNit());
        }

        // Calculate createdAt (date only) from createdAtDateTime
        if (message.getCreatedAtDateTime() != null) {
            try {
                LocalDateTime dateTime = LocalDateTime.parse(message.getCreatedAtDateTime().substring(0, 19));
                entity.setCreatedAt(dateTime.toLocalDate().toString()); // YYYY-MM-DD format
            } catch (Exception e) {
                // Fallback to current date if parsing fails
                entity.setCreatedAt(LocalDateTime.now().toLocalDate().toString());
            }
        } else {
            entity.setCreatedAt(LocalDateTime.now().toLocalDate().toString());
        }

        if (message.getCreditor() != null) {
           entity.setCreditor(CreditorMapper.toEntity(message.getCreditor()));
        }
        
        entity.setStatus("RCVD");
        
        return entity;
    }
}