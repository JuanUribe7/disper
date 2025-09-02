package co.com.redeban.sqs.sender;

import co.com.redeban.model.disbursementmessage.PayoutMessage;
import co.com.redeban.model.disbursementmessage.gateways.PayoutMessageSender;
import co.com.redeban.sqs.sender.config.SQSSenderProperties;
import co.com.redeban.sqs.sender.dto.PayoutMessageDTO;
import co.com.redeban.sqs.sender.mapper.PayoutMessageMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import software.amazon.awssdk.services.sqs.SqsAsyncClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;
import software.amazon.awssdk.services.sqs.model.SendMessageResponse;

@Service
@Slf4j
public class SQSSender implements PayoutMessageSender {
    private final SQSSenderProperties properties;
    private final SqsAsyncClient client;
    private final ObjectMapper jacksonMapper;
    
    public SQSSender(SQSSenderProperties properties, 
                     @Qualifier("configSqs") SqsAsyncClient client, 
                     ObjectMapper jacksonMapper) {
        this.properties = properties;
        this.client = client;
        this.jacksonMapper = jacksonMapper;
    }

  @Override
  public Mono<String> send(PayoutMessage message) {
    return Mono.fromCallable(() -> {
                  PayoutMessageDTO messageDTO = PayoutMessageMapper.toDisbursementMessageDTO(message);
                      return buildRequest(jacksonMapper.writeValueAsString(messageDTO), message.getRequestId());
                })
                .flatMap(request -> Mono.fromFuture(client.sendMessage(request)))
                .doOnNext(response -> log.debug("Message sent {}", response.messageId()))
                .map(SendMessageResponse::messageId);
  }

  private SendMessageRequest buildRequest(String message, String disbursementId) {
    return SendMessageRequest.builder()
                             .queueUrl(properties.queueUrl())
                             .messageBody(message)
                             .messageGroupId(disbursementId)
                             .build();
  }
}
