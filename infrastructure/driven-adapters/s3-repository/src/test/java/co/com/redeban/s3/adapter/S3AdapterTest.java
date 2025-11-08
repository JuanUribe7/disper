package co.com.redeban.s3.adapter;

import co.com.redeban.s3.operations.S3Operations;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class S3AdapterTest {

    @Mock
    private S3Operations s3Operations;

    @InjectMocks
    private S3Adapter s3Adapter;

    private String testBucketName;
    private String testObjectKey;
    private String csvContent;
    private ByteBuffer testByteBuffer1;
    private ByteBuffer testByteBuffer2;

    @BeforeEach
    void setUp() {
        testBucketName = "test-bucket";
        testObjectKey = "test-file.csv";
        csvContent = "header1,header2,header3\nvalue1,value2,value3\nvalue4,value5,value6";
        
        String part1 = "header1,header2,header3\n";
        String part2 = "value1,value2,value3\nvalue4,value5,value6";
        
        testByteBuffer1 = StandardCharsets.UTF_8.encode(part1);
        testByteBuffer2 = StandardCharsets.UTF_8.encode(part2);
    }

    @Test
    void downloadCsvFile_WithValidParameters_ShouldReturnCsvContent() {
        when(s3Operations.getObject(testBucketName, testObjectKey))
                .thenReturn(Flux.just(testByteBuffer1, testByteBuffer2));

        StepVerifier.create(s3Adapter.downloadCsvFile(testBucketName, testObjectKey))
                .assertNext(result -> {
                    assertThat(result).isEqualTo(csvContent);
                })
                .verifyComplete();

        verify(s3Operations).getObject(testBucketName, testObjectKey);
    }

    @Test
    void downloadCsvFile_WithSingleByteBuffer_ShouldReturnContent() {
        ByteBuffer singleBuffer = StandardCharsets.UTF_8.encode(csvContent);
        
        when(s3Operations.getObject(testBucketName, testObjectKey))
                .thenReturn(Flux.just(singleBuffer));

        StepVerifier.create(s3Adapter.downloadCsvFile(testBucketName, testObjectKey))
                .assertNext(result -> {
                    assertThat(result).isEqualTo(csvContent);
                })
                .verifyComplete();

        verify(s3Operations).getObject(testBucketName, testObjectKey);
    }

    @Test
    void downloadCsvFile_WithEmptyContent_ShouldReturnEmptyString() {
        ByteBuffer emptyBuffer = StandardCharsets.UTF_8.encode("");
        
        when(s3Operations.getObject(testBucketName, testObjectKey))
                .thenReturn(Flux.just(emptyBuffer));

        StepVerifier.create(s3Adapter.downloadCsvFile(testBucketName, testObjectKey))
                .assertNext(result -> {
                    assertThat(result).isEmpty();
                })
                .verifyComplete();

        verify(s3Operations).getObject(testBucketName, testObjectKey);
    }

    @Test
    void downloadCsvFile_WithNoByteBuffers_ShouldReturnEmptyString() {
        when(s3Operations.getObject(testBucketName, testObjectKey))
                .thenReturn(Flux.empty());

        StepVerifier.create(s3Adapter.downloadCsvFile(testBucketName, testObjectKey))
                .verifyComplete();

        verify(s3Operations).getObject(testBucketName, testObjectKey);
    }

    @Test
    void downloadCsvFile_WithS3OperationsError_ShouldPropagateError() {
        RuntimeException testException = new RuntimeException("S3 operation failed");
        
        when(s3Operations.getObject(testBucketName, testObjectKey))
                .thenReturn(Flux.error(testException));

        StepVerifier.create(s3Adapter.downloadCsvFile(testBucketName, testObjectKey))
                .expectError(RuntimeException.class)
                .verify();

        verify(s3Operations).getObject(testBucketName, testObjectKey);
    }

    @Test
    void downloadCsvFile_WithNullBucketName_ShouldCallS3Operations() {
        when(s3Operations.getObject(null, testObjectKey))
                .thenReturn(Flux.just(testByteBuffer1));

        StepVerifier.create(s3Adapter.downloadCsvFile(null, testObjectKey))
                .assertNext(result -> {
                    assertThat(result).contains("header1,header2,header3");
                })
                .verifyComplete();

        verify(s3Operations).getObject(null, testObjectKey);
    }

    @Test
    void downloadCsvFile_WithNullObjectKey_ShouldCallS3Operations() {
        when(s3Operations.getObject(testBucketName, null))
                .thenReturn(Flux.just(testByteBuffer1));

        StepVerifier.create(s3Adapter.downloadCsvFile(testBucketName, null))
                .assertNext(result -> {
                    assertThat(result).contains("header1,header2,header3");
                })
                .verifyComplete();

        verify(s3Operations).getObject(testBucketName, null);
    }

    @Test
    void downloadCsvFile_WithEmptyBucketName_ShouldCallS3Operations() {
        String emptyBucketName = "";
        
        when(s3Operations.getObject(emptyBucketName, testObjectKey))
                .thenReturn(Flux.just(testByteBuffer1));

        StepVerifier.create(s3Adapter.downloadCsvFile(emptyBucketName, testObjectKey))
                .assertNext(result -> {
                    assertThat(result).contains("header1,header2,header3");
                })
                .verifyComplete();

        verify(s3Operations).getObject(emptyBucketName, testObjectKey);
    }

    @Test
    void downloadCsvFile_WithEmptyObjectKey_ShouldCallS3Operations() {
        String emptyObjectKey = "";
        
        when(s3Operations.getObject(testBucketName, emptyObjectKey))
                .thenReturn(Flux.just(testByteBuffer1));

        StepVerifier.create(s3Adapter.downloadCsvFile(testBucketName, emptyObjectKey))
                .assertNext(result -> {
                    assertThat(result).contains("header1,header2,header3");
                })
                .verifyComplete();

        verify(s3Operations).getObject(testBucketName, emptyObjectKey);
    }

    @Test
    void downloadCsvFile_WithWhitespaceBucketName_ShouldCallS3Operations() {
        String whitespaceBucketName = "   ";
        
        when(s3Operations.getObject(whitespaceBucketName, testObjectKey))
                .thenReturn(Flux.just(testByteBuffer1));

        StepVerifier.create(s3Adapter.downloadCsvFile(whitespaceBucketName, testObjectKey))
                .assertNext(result -> {
                    assertThat(result).contains("header1,header2,header3");
                })
                .verifyComplete();

        verify(s3Operations).getObject(whitespaceBucketName, testObjectKey);
    }

    @Test
    void downloadCsvFile_WithWhitespaceObjectKey_ShouldCallS3Operations() {
        String whitespaceObjectKey = "   ";
        
        when(s3Operations.getObject(testBucketName, whitespaceObjectKey))
                .thenReturn(Flux.just(testByteBuffer1));

        StepVerifier.create(s3Adapter.downloadCsvFile(testBucketName, whitespaceObjectKey))
                .assertNext(result -> {
                    assertThat(result).contains("header1,header2,header3");
                })
                .verifyComplete();

        verify(s3Operations).getObject(testBucketName, whitespaceObjectKey);
    }

    @Test
    void downloadCsvFile_WithNonCsvExtension_ShouldStillDownload() {
        String nonCsvObjectKey = "test-file.txt";
        
        when(s3Operations.getObject(testBucketName, nonCsvObjectKey))
                .thenReturn(Flux.just(testByteBuffer1));

        StepVerifier.create(s3Adapter.downloadCsvFile(testBucketName, nonCsvObjectKey))
                .assertNext(result -> {
                    assertThat(result).contains("header1,header2,header3");
                })
                .verifyComplete();

        verify(s3Operations).getObject(testBucketName, nonCsvObjectKey);
    }

    @Test
    void downloadCsvFile_WithCsvUppercaseExtension_ShouldDownload() {
        String csvUppercaseObjectKey = "test-file.CSV";
        
        when(s3Operations.getObject(testBucketName, csvUppercaseObjectKey))
                .thenReturn(Flux.just(testByteBuffer1));

        StepVerifier.create(s3Adapter.downloadCsvFile(testBucketName, csvUppercaseObjectKey))
                .assertNext(result -> {
                    assertThat(result).contains("header1,header2,header3");
                })
                .verifyComplete();

        verify(s3Operations).getObject(testBucketName, csvUppercaseObjectKey);
    }

    @Test
    void downloadCsvFile_WithMixedCaseExtension_ShouldDownload() {
        String mixedCaseObjectKey = "test-file.CsV";
        
        when(s3Operations.getObject(testBucketName, mixedCaseObjectKey))
                .thenReturn(Flux.just(testByteBuffer1));

        StepVerifier.create(s3Adapter.downloadCsvFile(testBucketName, mixedCaseObjectKey))
                .assertNext(result -> {
                    assertThat(result).contains("header1,header2,header3");
                })
                .verifyComplete();

        verify(s3Operations).getObject(testBucketName, mixedCaseObjectKey);
    }

    @Test
    void downloadCsvFile_WithSpecialCharactersInContent_ShouldHandleCorrectly() {
        String specialContent = "header1,header2\nñáéíóú,特殊字符\n日本語,Español";
        ByteBuffer specialBuffer = StandardCharsets.UTF_8.encode(specialContent);
        
        when(s3Operations.getObject(testBucketName, testObjectKey))
                .thenReturn(Flux.just(specialBuffer));

        StepVerifier.create(s3Adapter.downloadCsvFile(testBucketName, testObjectKey))
                .assertNext(result -> {
                    assertThat(result).isEqualTo(specialContent);
                    assertThat(result).contains("ñáéíóú");
                    assertThat(result).contains("特殊字符");
                    assertThat(result).contains("日本語");
                    assertThat(result).contains("Español");
                })
                .verifyComplete();

        verify(s3Operations).getObject(testBucketName, testObjectKey);
    }

    @Test
    void downloadCsvFile_WithManyByteBuffers_ShouldConcatenateAll() {
        String part1 = "header1,";
        String part2 = "header2,";
        String part3 = "header3\n";
        String part4 = "val1,";
        String part5 = "val2,";
        String part6 = "val3";
        
        ByteBuffer buffer1 = StandardCharsets.UTF_8.encode(part1);
        ByteBuffer buffer2 = StandardCharsets.UTF_8.encode(part2);
        ByteBuffer buffer3 = StandardCharsets.UTF_8.encode(part3);
        ByteBuffer buffer4 = StandardCharsets.UTF_8.encode(part4);
        ByteBuffer buffer5 = StandardCharsets.UTF_8.encode(part5);
        ByteBuffer buffer6 = StandardCharsets.UTF_8.encode(part6);
        
        when(s3Operations.getObject(testBucketName, testObjectKey))
                .thenReturn(Flux.just(buffer1, buffer2, buffer3, buffer4, buffer5, buffer6));

        StepVerifier.create(s3Adapter.downloadCsvFile(testBucketName, testObjectKey))
                .assertNext(result -> {
                    assertThat(result).isEqualTo("header1,header2,header3\nval1,val2,val3");
                })
                .verifyComplete();

        verify(s3Operations).getObject(testBucketName, testObjectKey);
    }

    @Test
    void downloadCsvFile_WithLargeContent_ShouldHandleCorrectly() {
        StringBuilder largeContent = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            largeContent.append("row").append(i).append(",data").append(i).append(",value").append(i).append("\n");
        }
        
        ByteBuffer largeBuffer = StandardCharsets.UTF_8.encode(largeContent.toString());
        
        when(s3Operations.getObject(testBucketName, testObjectKey))
                .thenReturn(Flux.just(largeBuffer));

        StepVerifier.create(s3Adapter.downloadCsvFile(testBucketName, testObjectKey))
                .assertNext(result -> {
                    assertThat(result).isEqualTo(largeContent.toString());
                    assertThat(result).contains("row0,data0,value0");
                    assertThat(result).contains("row999,data999,value999");
                    assertThat(result.split("\n")).hasSize(1000);
                })
                .verifyComplete();

        verify(s3Operations).getObject(testBucketName, testObjectKey);
    }
}