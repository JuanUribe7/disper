package co.com.redeban.dynamodb;

import co.com.redeban.dynamodb.entity.DisburserNameEntity;
import co.com.redeban.dynamodb.entity.DisburserDigitalTokenEntity;
import co.com.redeban.model.disburser.Disburser;
import co.com.redeban.model.disburser.Contact;
import co.com.redeban.model.disburser.Account;
import co.com.redeban.model.disburser.gateways.DisburserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedAsyncClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbAsyncTable;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.model.Page;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;

import java.util.Objects;

@Repository
public class DisburserDynamoDBAdapter implements DisburserRepository {

  private static final String NAME_PREFIX = "name#";
  private static final String DIGITAL_TOKEN_PREFIX = "digital-token#";

  private final DynamoDbAsyncTable<DisburserNameEntity> nameSortKey;
  private final DynamoDbAsyncTable<DisburserDigitalTokenEntity> tokenSortKey;

  public DisburserDynamoDBAdapter(DynamoDbEnhancedAsyncClient connectionFactory,
                                  @Value("${aws.dynamodb.tableName}") String tableName) {
    this.nameSortKey = connectionFactory.table(tableName, TableSchema.fromBean(DisburserNameEntity.class));
    this.tokenSortKey = connectionFactory.table(tableName, TableSchema.fromBean(DisburserDigitalTokenEntity.class));
  }

  @Override
  public Mono<Disburser> findByNitAndDigitalToken(String nit, String digitalToken) {
    String digitalTokenSortKey = DIGITAL_TOKEN_PREFIX + digitalToken;

    Mono<DisburserNameEntity> nameMono = findNameEntity(nit);

    Mono<DisburserDigitalTokenEntity> tokenMono = Mono.fromFuture(
        tokenSortKey.getItem(Key.builder()
                                .partitionValue(nit)
                                .sortValue(digitalTokenSortKey)
                                .build())
    );

    return Mono.zip(nameMono, tokenMono)
               .map(tuple -> {
                 DisburserNameEntity nameEntity = tuple.getT1();
                 DisburserDigitalTokenEntity tokenEntity = tuple.getT2();

                 return mapToDomain(nameEntity, tokenEntity, digitalToken);
               })
               .filter(Objects::nonNull);
  }

  private Mono<DisburserNameEntity> findNameEntity(String nit) {
    return Mono.from(
                   nameSortKey.query(builder -> builder
                       .queryConditional(QueryConditional
                                             .sortBeginsWith(Key.builder()
                                                                .partitionValue(nit)
                                                                .sortValue(NAME_PREFIX)
                                                                .build()))
                       .limit(1)
                   )
               )
               .flatMapIterable(Page::items)
               .collectList()
               .mapNotNull(items -> items.isEmpty() ? null : items.getFirst());
  }

  private Disburser mapToDomain(DisburserNameEntity nameEntity, DisburserDigitalTokenEntity tokenEntity, String digitalToken) {
    if (nameEntity == null || tokenEntity == null) {
      return null;
    }

    String name = nameEntity.getType().startsWith(NAME_PREFIX) ?
                  nameEntity.getType().substring(NAME_PREFIX.length()) : nameEntity.getType();

    Contact contact = null;
    if (nameEntity.getContact() != null) {
      contact = Contact.builder()
                       .address(nameEntity.getContact().getAddress())
                       .postalCode(nameEntity.getContact().getPostalCode())
                       .daneCode(nameEntity.getContact().getDaneCode())
                       .townName(nameEntity.getContact().getTownName())
                       .country(nameEntity.getContact().getCountry())
                       .mobileNumber(nameEntity.getContact().getMobileNumber())
                       .email(nameEntity.getContact().getEmail())
                       .build();
    }

    Account account = null;
    if (tokenEntity.getAccount() != null) {
      account = Account.builder()
                       .cu(tokenEntity.getAccount().getCu())
                       .fiid(tokenEntity.getAccount().getFiid())
                       .typeAccount(tokenEntity.getAccount().getTypeAccount())
                       .accountNumber(tokenEntity.getAccount().getAccountNumber())
                       .ageAccount(tokenEntity.getAccount().getAgeAccount())
                       .build();
    }

    Boolean isActive = nameEntity.getIsActive() != null && tokenEntity.getIsActive() != null &&
        nameEntity.getIsActive() && tokenEntity.getIsActive();

    return Disburser.builder()
                    .name(name)
                    .nit(nameEntity.getNit())
                    .digitalToken(digitalToken)
                    .contact(contact)
                    .account(account)
                    .isActive(isActive)
                    .build();
  }
}
