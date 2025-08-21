package co.com.redeban.sqs.sender;

import co.com.redeban.model.disbursementmessage.DisbursementMessage;
import co.com.redeban.sqs.sender.config.SQSSenderProperties;
import co.com.redeban.sqs.sender.dto.DisbursementMessageDTO;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import software.amazon.awssdk.services.sqs.SqsAsyncClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;
import software.amazon.awssdk.services.sqs.model.SendMessageResponse;

import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class SQSSenderTest {

  @Mock
  private SQSSenderProperties properties;

  @Mock
  private SqsAsyncClient client;

  @Mock
  private ObjectMapper jacksonMapper;

  @InjectMocks
  private SQSSender sqsSender;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
  }

  @Test
  void shouldSendMessageSuccessfully() throws JsonProcessingException {
    DisbursementMessage message = mock(DisbursementMessage.class);
    String messageJson = "{\"key\":\"value\"}";
    String queueUrl = "queue-url";
    String messageId = "message-id-123";

    SendMessageResponse response = SendMessageResponse.builder()
                                                      .messageId(messageId)
                                                      .build();

    CompletableFuture<SendMessageResponse> future = CompletableFuture.completedFuture(response);

    when(jacksonMapper.writeValueAsString(any(DisbursementMessageDTO.class))).thenReturn(messageJson);
    when(properties.queueUrl()).thenReturn(queueUrl);
    when(client.sendMessage(any(SendMessageRequest.class))).thenReturn(future);

    Mono<String> result = sqsSender.send(message);

    StepVerifier.create(result)
                .expectNext(messageId)
                .verifyComplete();

    verify(jacksonMapper).writeValueAsString(any(DisbursementMessageDTO.class));
    verify(properties).queueUrl();

    ArgumentCaptor<SendMessageRequest> requestCaptor = ArgumentCaptor.forClass(SendMessageRequest.class);
    verify(client).sendMessage(requestCaptor.capture());
    SendMessageRequest capturedRequest = requestCaptor.getValue();
    assertEquals(queueUrl, capturedRequest.queueUrl());
    assertEquals(messageJson, capturedRequest.messageBody());
  }

  @Test
  void shouldHandleSQSClientException() throws JsonProcessingException {
    DisbursementMessage message = mock(DisbursementMessage.class);
    String messageJson = "{\"key\":\"value\"}";
    String queueUrl = "queue-url";
    RuntimeException sqsException = new RuntimeException("SQS error");

    CompletableFuture<SendMessageResponse> future = new CompletableFuture<>();
    future.completeExceptionally(sqsException);

    when(jacksonMapper.writeValueAsString(any(DisbursementMessageDTO.class))).thenReturn(messageJson);
    when(properties.queueUrl()).thenReturn(queueUrl);
    when(client.sendMessage(any(SendMessageRequest.class))).thenReturn(future);

    Mono<String> result = sqsSender.send(message);

    StepVerifier.create(result)
                .expectErrorMatches(throwable -> throwable instanceof RuntimeException)
                .verify();

    verify(jacksonMapper).writeValueAsString(any(DisbursementMessageDTO.class));
    verify(properties).queueUrl();
    verify(client).sendMessage(any(SendMessageRequest.class));
  }

}