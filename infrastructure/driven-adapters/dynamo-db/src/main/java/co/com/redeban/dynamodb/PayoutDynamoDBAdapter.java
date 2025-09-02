package co.com.redeban.dynamodb;

import co.com.redeban.dynamodb.entity.AccountEntity;
import co.com.redeban.dynamodb.entity.ContactEntity;
import co.com.redeban.dynamodb.entity.DisbursementEntity;
import co.com.redeban.model.payer.Payer;
import co.com.redeban.model.payout.Payout;
import co.com.redeban.model.payout.gateways.PayoutRepository;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedAsyncClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbAsyncTable;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;

@Repository
public class PayoutDynamoDBAdapter implements PayoutRepository {

    private final DynamoDbAsyncTable<DisbursementEntity> dispersionTable;

    public PayoutDynamoDBAdapter(DynamoDbEnhancedAsyncClient connectionFactory,
                                 @Value("${aws.dynamodb.payoutsTableName}") String tableName) {
        this.dispersionTable = connectionFactory.table(tableName, TableSchema.fromBean(DisbursementEntity.class));

    }

    @Override
    public Mono<Void> save(Payout payout, Payer payer, String disbursementId) {

        return Mono.fromFuture(dispersionTable.putItem(toEntity(payout, payer, disbursementId)))
                .then();
    }

    public static DisbursementEntity toEntity(Payout payout, Payer payer, String disbursementId) {


        ContactEntity contactEntity = getContactEntity(payer);
        AccountEntity accountEntity = new AccountEntity();
        accountEntity.setCu(payer.getAccount().getCu());
        accountEntity.setFiid(payer.getAccount().getFiid());
        accountEntity.setTypeAccount(payer.getAccount().getTypeAccount());
        accountEntity.setAccountNumber(payer.getAccount().getAccountNumber());
        accountEntity.setAgeAccount(payer.getAccount().getAgeAccount());


        DisbursementEntity disbursementEntity = new DisbursementEntity();
        disbursementEntity.setNit(payout.getNit());
        disbursementEntity.setRequestId(disbursementId);
        disbursementEntity.setOriginDateTime(payout.getOriginDateTime());
        disbursementEntity.setDispersionDateTime(payout.getDispersionDateTime());
        disbursementEntity.setCreatedAtDateTime(payout.getCreatedAtDateTime());
        disbursementEntity.setDispersionReference(payout.getDispersionReference());
        disbursementEntity.setSprintNumberOfTransactions(payout.getRecipients() != null ? payout.getRecipients().size() : 0);
        disbursementEntity.setTotalAmount(payout.getTotalAmount());
        disbursementEntity.setOrigin(payout.getOrigin());
        disbursementEntity.setxForwarderFor(payout.getXForwardedFor());
        disbursementEntity.setAccount(accountEntity);
        disbursementEntity.setDebtor(contactEntity);

        return disbursementEntity;
    }

    private static ContactEntity getContactEntity(Payer payer) {
        ContactEntity contactEntity = new ContactEntity();
        contactEntity.setAddress(payer.getContact().getAddress());
        contactEntity.setPostalCode(payer.getContact().getPostalCode());
        contactEntity.setDaneCode(payer.getContact().getDaneCode());
        contactEntity.setTownName(payer.getContact().getTownName());
        contactEntity.setCountry(payer.getContact().getCountry());
        contactEntity.setMobileNumber(payer.getContact().getMobileNumber());
        contactEntity.setEmail(payer.getContact().getEmail());
        return contactEntity;
    }
}