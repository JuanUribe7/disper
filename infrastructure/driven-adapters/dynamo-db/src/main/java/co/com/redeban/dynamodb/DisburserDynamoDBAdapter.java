package co.com.redeban.dynamodb;

import co.com.redeban.dynamodb.entity.DisburserEntity;
import co.com.redeban.dynamodb.helper.TemplateAdapterOperations;
import co.com.redeban.model.disburser.Disburser;
import co.com.redeban.model.disburser.gateways.DisburserRepository;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedAsyncClient;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryEnhancedRequest;

@Repository
public class DisburserDynamoDBAdapter extends TemplateAdapterOperations<Disburser, String, DisburserEntity> implements DisburserRepository {

  public DisburserDynamoDBAdapter(DynamoDbEnhancedAsyncClient connectionFactory,
                                  ObjectMapper mapper,
                                  @Value("${aws.dynamodb.tableName}") String tableName,
                                  @Value("${aws.dynamodb.indexName}") String indexName) {
    super(connectionFactory, mapper, d -> mapper.map(d, Disburser.class), tableName, indexName);
  }

  @Override
  public Mono<Disburser> findByKey(String key) {
    QueryEnhancedRequest queryRequest = QueryEnhancedRequest.builder()
                                                            .queryConditional(QueryConditional.keyEqualTo(Key.builder()
                                                                                                             .partitionValue(key)
                                                                                                             .build()))
                                                            .build();

    return queryByIndex(queryRequest)
            .flatMap(list -> {
              if (list.isEmpty()) {
                return Mono.empty();
              } else {
                return Mono.just(list.getFirst());
              }
            });
  }
}
