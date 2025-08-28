package co.com.redeban.dynamodb;

import co.com.redeban.dynamodb.entity.AccountEntity;
import co.com.redeban.dynamodb.entity.ContactEntity;
import co.com.redeban.dynamodb.entity.DisbursementEntity;
import co.com.redeban.model.disbursement.Disbursement;
import co.com.redeban.model.disbursement.gateways.DisbursementRepository;
import co.com.redeban.model.disburser.Disburser;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedAsyncClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbAsyncTable;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;

import java.util.UUID;

@Repository
public class DisbursementDynamoDBAdapter implements DisbursementRepository {

    private final DynamoDbAsyncTable<DisbursementEntity> dispersionTable;

    public DisbursementDynamoDBAdapter(DynamoDbEnhancedAsyncClient connectionFactory,
                                       @Value("${aws.dynamodb.otherTableName}") String tableName) {
        this.dispersionTable = connectionFactory.table(tableName, TableSchema.fromBean(DisbursementEntity.class));

    }

    @Override
    public Mono<Void> save(Disbursement disbursement, Disburser disburser) {

        return Mono.fromFuture(dispersionTable.putItem(toEntity(disbursement, disburser)))
                .then();
    }

    public static DisbursementEntity toEntity(Disbursement disbursement, Disburser disburser) {

        String requestId = UUID.randomUUID().toString();

        ContactEntity contactEntity = new ContactEntity();
        contactEntity.setAddress(disburser.getContact().getAddress());
        contactEntity.setPostalCode(disburser.getContact().getPostalCode());
        contactEntity.setDaneCode(disburser.getContact().getDaneCode());
        contactEntity.setTownName(disburser.getContact().getTownName());
        contactEntity.setCountry(disburser.getContact().getCountry());
        contactEntity.setMobileNumber(disburser.getContact().getMobileNumber());
        contactEntity.setEmail(disburser.getContact().getEmail());

        AccountEntity accountEntity = new AccountEntity();
        accountEntity.setCu(disburser.getAccount().getCu());
        accountEntity.setFiid(disburser.getAccount().getFiid());
        accountEntity.setTypeAccount(disburser.getAccount().getTypeAccount());
        accountEntity.setAccountNumber(disburser.getAccount().getAccountNumber());
        accountEntity.setAgeAccount(disburser.getAccount().getAgeAccount());


        DisbursementEntity disbursementEntity = new DisbursementEntity();
        disbursementEntity.setNit(disbursement.getNit());
        disbursementEntity.setRequestId(requestId);
        disbursementEntity.setOriginDateTime(disbursement.getOriginDateTime());
        disbursementEntity.setDispersionDateTime(disbursement.getDispersionDateTime());
        disbursementEntity.setCreatedAtDateTime(disbursement.getCreatedAtDateTime());
        disbursementEntity.setDispersionReference(disbursement.getDispersionReference());
        disbursementEntity.setSprintNumberOfTransactions(disbursement.getRecipients() != null ? disbursement.getRecipients().size() : 0);
        disbursementEntity.setTotalAmount(disbursement.getTotalAmount());
        disbursementEntity.setOrigin(disbursement.getOrigin());
        disbursementEntity.setxForwarderFor(disbursement.getXForwardedFor());
        disbursementEntity.setAccount(accountEntity);
        disbursementEntity.setDebtor(contactEntity);

        return disbursementEntity;
    }
}