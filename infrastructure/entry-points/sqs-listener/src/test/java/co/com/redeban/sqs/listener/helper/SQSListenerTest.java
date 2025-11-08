package co.com.redeban.sqs.listener.helper;

import co.com.redeban.sqs.listener.config.SQSProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import software.amazon.awssdk.services.sqs.SqsAsyncClient;
import software.amazon.awssdk.services.sqs.model.DeleteMessageRequest;
import software.amazon.awssdk.services.sqs.model.DeleteMessageResponse;
import software.amazon.awssdk.services.sqs.model.Message;
import software.amazon.awssdk.services.sqs.model.ReceiveMessageRequest;
import software.amazon.awssdk.services.sqs.model.ReceiveMessageResponse;

import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SQSListenerTest {

    @Mock
    private SqsAsyncClient asyncClient;

    @Mock
    private Function<Message, Mono<Void>> processor;

    private SQSProperties sqsProperties;
    private Message testMessage;
    private DeleteMessageResponse deleteMessageResponse;
    private ReceiveMessageResponse receiveMessageResponse;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        sqsProperties = new SQSProperties(
                "us-east-1",
                "http://localhost:4566",
                "http://localhost:4566/00000000000/queueName",
                20,
                30,
                10,
                2
        );

        testMessage = Message.builder()
                .body("test message body")
                .receiptHandle("test-receipt-handle")
                .messageId("test-message-id")
                .build();
        
        deleteMessageResponse = DeleteMessageResponse.builder().build();
        receiveMessageResponse = ReceiveMessageResponse.builder().messages(testMessage).build();
    }

    @Test
    void start_ShouldReturnSelfAndStartListener() {
        when(processor.apply(any(Message.class))).thenReturn(Mono.empty());
        when(asyncClient.receiveMessage(any(ReceiveMessageRequest.class)))
                .thenReturn(CompletableFuture.completedFuture(receiveMessageResponse));
        when(asyncClient.deleteMessage(any(DeleteMessageRequest.class)))
                .thenReturn(CompletableFuture.completedFuture(deleteMessageResponse));

        SQSListener sqsListener = SQSListener.builder()
                .client(asyncClient)
                .properties(sqsProperties)
                .processor(processor)
                .operation("test-operation")
                .build();

        SQSListener result = sqsListener.start();
        
        assertThat(result).isSameAs(sqsListener);
        
        String operation = (String) ReflectionTestUtils.getField(sqsListener, "operation");
        assertThat(operation).isEqualTo("MessageFrom:http://localhost:4566/00000000000/queueName");
    }

    @Test
    void listen_WithSuccessfulProcessing_ShouldProcessAndConfirmMessage() {
        when(processor.apply(testMessage)).thenReturn(Mono.empty());
        when(asyncClient.receiveMessage(any(ReceiveMessageRequest.class)))
                .thenReturn(CompletableFuture.completedFuture(receiveMessageResponse));
        when(asyncClient.deleteMessage(any(DeleteMessageRequest.class)))
                .thenReturn(CompletableFuture.completedFuture(deleteMessageResponse));

        SQSListener sqsListener = SQSListener.builder()
                .client(asyncClient)
                .properties(sqsProperties)
                .processor(processor)
                .build();

        Flux<Void> listenFlow = ReflectionTestUtils.invokeMethod(sqsListener, "listen");

        StepVerifier.create(listenFlow.take(1))
                .verifyComplete();

        verify(processor).apply(testMessage);
        verify(asyncClient).receiveMessage(any(ReceiveMessageRequest.class));
        verify(asyncClient).deleteMessage(any(DeleteMessageRequest.class));
    }

    @Test
    void listen_WithProcessorError_ShouldContinueListening() {
        when(processor.apply(testMessage)).thenReturn(Mono.error(new RuntimeException("Processing failed")));
        when(asyncClient.receiveMessage(any(ReceiveMessageRequest.class)))
                .thenReturn(CompletableFuture.completedFuture(receiveMessageResponse));

        SQSListener sqsListener = SQSListener.builder()
                .client(asyncClient)
                .properties(sqsProperties)
                .processor(processor)
                .build();

        Flux<Void> listenFlow = ReflectionTestUtils.invokeMethod(sqsListener, "listen");

        StepVerifier.create(listenFlow.take(1))
                .verifyComplete();

        verify(processor).apply(testMessage);
        verify(asyncClient).receiveMessage(any(ReceiveMessageRequest.class));
        verify(asyncClient, never()).deleteMessage(any(DeleteMessageRequest.class));
    }

    @Test
    void listenRetryRepeat_WithError_ShouldRetryAndRepeat() {
        when(asyncClient.receiveMessage(any(ReceiveMessageRequest.class)))
                .thenReturn(CompletableFuture.failedFuture(new RuntimeException("SQS Error")));

        SQSListener sqsListener = SQSListener.builder()
                .client(asyncClient)
                .properties(sqsProperties)
                .processor(processor)
                .build();

        Flux<Void> listenRetryRepeatFlow = ReflectionTestUtils.invokeMethod(sqsListener, "listenRetryRepeat");

        StepVerifier.create(listenRetryRepeatFlow.take(1).timeout(Duration.ofMillis(50)))
                .expectError()
                .verify();

        verify(asyncClient, atLeastOnce()).receiveMessage(any(ReceiveMessageRequest.class));
    }

    @Test
    void getMessages_WithMultipleMessages_ShouldReturnAllMessages() {
        Message message1 = Message.builder().messageId("msg1").body("body1").build();
        Message message2 = Message.builder().messageId("msg2").body("body2").build();
        ReceiveMessageResponse multiMessageResponse = ReceiveMessageResponse.builder()
                .messages(List.of(message1, message2))
                .build();

        when(asyncClient.receiveMessage(any(ReceiveMessageRequest.class)))
                .thenReturn(CompletableFuture.completedFuture(multiMessageResponse));

        SQSListener sqsListener = SQSListener.builder()
                .client(asyncClient)
                .properties(sqsProperties)
                .processor(processor)
                .build();

        Flux<Message> getMessagesFlow = ReflectionTestUtils.invokeMethod(sqsListener, "getMessages");

        StepVerifier.create(getMessagesFlow)
                .expectNext(message1)
                .expectNext(message2)
                .verifyComplete();
    }

    @Test
    void getMessages_WithNoMessages_ShouldReturnEmpty() {
        ReceiveMessageResponse emptyResponse = ReceiveMessageResponse.builder()
                .messages(Collections.emptyList())
                .build();

        when(asyncClient.receiveMessage(any(ReceiveMessageRequest.class)))
                .thenReturn(CompletableFuture.completedFuture(emptyResponse));

        SQSListener sqsListener = SQSListener.builder()
                .client(asyncClient)
                .properties(sqsProperties)
                .processor(processor)
                .build();

        Flux<Message> getMessagesFlow = ReflectionTestUtils.invokeMethod(sqsListener, "getMessages");

        StepVerifier.create(getMessagesFlow)
                .verifyComplete();
    }

    @Test
    void confirm_WithValidMessage_ShouldDeleteMessage() {
        when(asyncClient.deleteMessage(any(DeleteMessageRequest.class)))
                .thenReturn(CompletableFuture.completedFuture(deleteMessageResponse));

        SQSListener sqsListener = SQSListener.builder()
                .client(asyncClient)
                .properties(sqsProperties)
                .processor(processor)
                .build();

        Mono<Void> confirmFlow = ReflectionTestUtils.invokeMethod(sqsListener, "confirm", testMessage);

        StepVerifier.create(confirmFlow)
                .verifyComplete();

        verify(asyncClient).deleteMessage(argThat((DeleteMessageRequest request) -> 
                request.receiptHandle().equals("test-receipt-handle") &&
                request.queueUrl().equals(sqsProperties.queueUrl())
        ));
    }

    @Test
    void confirm_WithDeleteError_ShouldPropagateError() {
        when(asyncClient.deleteMessage(any(DeleteMessageRequest.class)))
                .thenReturn(CompletableFuture.failedFuture(new RuntimeException("Delete failed")));

        SQSListener sqsListener = SQSListener.builder()
                .client(asyncClient)
                .properties(sqsProperties)
                .processor(processor)
                .build();

        Mono<Void> confirmFlow = ReflectionTestUtils.invokeMethod(sqsListener, "confirm", testMessage);

        StepVerifier.create(confirmFlow)
                .expectError(CompletionException.class)
                .verify();
    }

    @Test
    void getReceiveMessageRequest_ShouldCreateCorrectRequest() {
        SQSListener sqsListener = SQSListener.builder()
                .client(asyncClient)
                .properties(sqsProperties)
                .processor(processor)
                .build();

        ReceiveMessageRequest request = ReflectionTestUtils.invokeMethod(sqsListener, "getReceiveMessageRequest");

        assertThat(request.queueUrl()).isEqualTo(sqsProperties.queueUrl());
        assertThat(request.maxNumberOfMessages()).isEqualTo(sqsProperties.maxNumberOfMessages());
        assertThat(request.waitTimeSeconds()).isEqualTo(sqsProperties.waitTimeSeconds());
        assertThat(request.visibilityTimeout()).isEqualTo(sqsProperties.visibilityTimeoutSeconds());
    }

    @Test
    void getDeleteMessageRequest_ShouldCreateCorrectRequest() {
        String receiptHandle = "test-receipt-handle";

        SQSListener sqsListener = SQSListener.builder()
                .client(asyncClient)
                .properties(sqsProperties)
                .processor(processor)
                .build();

        DeleteMessageRequest request = ReflectionTestUtils.invokeMethod(sqsListener, "getDeleteMessageRequest", receiptHandle);

        assertThat(request.queueUrl()).isEqualTo(sqsProperties.queueUrl());
        assertThat(request.receiptHandle()).isEqualTo(receiptHandle);
    }

    @Test
    void builderPattern_ShouldCreateCorrectInstance() {
        SQSListener sqsListener = SQSListener.builder()
                .client(asyncClient)
                .properties(sqsProperties)
                .processor(processor)
                .operation("custom-operation")
                .build();

        assertThat(ReflectionTestUtils.getField(sqsListener, "client")).isEqualTo(asyncClient);
        assertThat(ReflectionTestUtils.getField(sqsListener, "properties")).isEqualTo(sqsProperties);
        assertThat(ReflectionTestUtils.getField(sqsListener, "processor")).isEqualTo(processor);
        assertThat((String) ReflectionTestUtils.getField(sqsListener, "operation")).isEqualTo("custom-operation");
    }
}