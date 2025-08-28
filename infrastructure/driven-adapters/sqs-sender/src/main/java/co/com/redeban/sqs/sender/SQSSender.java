package co.com.redeban.sqs.sender;

import co.com.redeban.model.disbursementmessage.DisbursementMessage;
import co.com.redeban.model.disbursementmessage.gateways.DisbursementMessageSender;
import co.com.redeban.sqs.sender.config.SQSSenderProperties;
import co.com.redeban.sqs.sender.dto.DisbursementMessageDTO;
import co.com.redeban.sqs.sender.mapper.DisbursementMessageMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import software.amazon.awssdk.services.sqs.SqsAsyncClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;
import software.amazon.awssdk.services.sqs.model.SendMessageResponse;

@Service
@Slf4j
@RequiredArgsConstructor
public class SQSSender implements DisbursementMessageSender {
    private final SQSSenderProperties properties;
    private final SqsAsyncClient client;
    private final ObjectMapper jacksonMapper;

  @Override
  public Mono<String> send(DisbursementMessage message) {
    return Mono.fromCallable(() -> {
                  DisbursementMessageDTO messageDTO = DisbursementMessageMapper.toDisbursementMessageDTO(message);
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
