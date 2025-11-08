package co.com.redeban.s3.operations;

import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.core.async.AsyncRequestBody;
import software.amazon.awssdk.core.async.AsyncResponseTransformer;
import software.amazon.awssdk.services.s3.S3AsyncClient;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.ListObjectsRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Object;

import java.io.File;
import java.nio.ByteBuffer;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class S3Operations {

    private final S3AsyncClient s3AsyncClient;


    public Mono<Boolean> uploadObject(String bucketName,String objectKey, byte[] fileContent) {
        return Mono.fromFuture(
                s3AsyncClient.putObject(configurePutObject(bucketName,objectKey),
                        AsyncRequestBody.fromBytes(fileContent)))
                .map(response -> {
                    boolean success = response.sdkHttpResponse().isSuccessful();
                    if (success) {
                        log.info("Successfully uploaded object to S3 - bucket: {}, key: {}, size: {} bytes", 
                                bucketName, objectKey, fileContent.length);
                    } else {
                        log.error("Failed to upload object to S3 - bucket: {}, key: {}, status: {}", 
                                bucketName, objectKey, response.sdkHttpResponse().statusCode());
                    }
                    return success;
                })
                .doOnError(error -> log.error("Error uploading object to S3 - bucket: {}, key: {}", 
                        bucketName, objectKey, error));
    }

    public Mono<Boolean> uploadObject(String bucketName,String objectKey, String fileContent) {
        return Mono.fromFuture(
                s3AsyncClient.putObject(configurePutObject(bucketName,objectKey),
                        AsyncRequestBody.fromString(fileContent)))
                .map(response -> {
                    boolean success = response.sdkHttpResponse().isSuccessful();
                    if (success) {
                        log.info("Successfully uploaded string content to S3 - bucket: {}, key: {}, size: {} chars", 
                                bucketName, objectKey, fileContent.length());
                    } else {
                        log.error("Failed to upload string content to S3 - bucket: {}, key: {}, status: {}", 
                                bucketName, objectKey, response.sdkHttpResponse().statusCode());
                    }
                    return success;
                })
                .doOnError(error -> log.error("Error uploading string content to S3 - bucket: {}, key: {}", 
                        bucketName, objectKey, error));
    }

    public Mono<Boolean> uploadObject(String bucketName,String objectKey, File fileContent) {
        return Mono.fromFuture(
                s3AsyncClient.putObject(configurePutObject(bucketName,objectKey),
                        AsyncRequestBody.fromFile(fileContent)))
                .map(response -> {
                    boolean success = response.sdkHttpResponse().isSuccessful();
                    if (success) {
                        log.info("Successfully uploaded file to S3 - bucket: {}, key: {}, file: {}, size: {} bytes", 
                                bucketName, objectKey, fileContent.getName(), fileContent.length());
                    } else {
                        log.error("Failed to upload file to S3 - bucket: {}, key: {}, file: {}, status: {}", 
                                bucketName, objectKey, fileContent.getName(), response.sdkHttpResponse().statusCode());
                    }
                    return success;
                })
                .doOnError(error -> log.error("Error uploading file to S3 - bucket: {}, key: {}, file: {}", 
                        bucketName, objectKey, fileContent.getName(), error));
    }

    public Mono<List<S3Object>> listBucketObjects(String bucketName){
        return Mono.fromFuture(s3AsyncClient.listObjects(ListObjectsRequest
                .builder()
                .bucket(bucketName)
                .build()))
                .map(response -> {
                    List<S3Object> objects = response.contents();
                    log.info("Listed {} objects from S3 bucket: {}", objects.size(), bucketName);
                    return objects;
                })
                .doOnError(error -> log.error("Error listing objects from S3 bucket: {}", bucketName, error));
    }

    public Flux<ByteBuffer> getObject(String bucketName,String objectKey) {
        log.info("Starting download of object from S3 - bucket: {}, key: {}", bucketName, objectKey);
        return Mono.fromFuture(s3AsyncClient.getObject(GetObjectRequest.builder()
                .key(objectKey)
                .bucket(bucketName)
                .build(), AsyncResponseTransformer.toPublisher()))
                .doOnSuccess(response -> log.info("Successfully initiated download from S3 - bucket: {}, key: {}", 
                        bucketName, objectKey))
                .doOnError(error -> log.error("Error downloading object from S3 - bucket: {}, key: {}", 
                        bucketName, objectKey, error))
                .flatMapMany(Flux::from);
    }

    public Mono<Boolean> deleteObject(String bucketName,String objectKey) {
        return Mono.fromFuture(s3AsyncClient.deleteObject(DeleteObjectRequest.builder()
                .key(objectKey)
                .bucket(bucketName).build()))
                .map(response -> {
                    boolean success = response.sdkHttpResponse().isSuccessful();
                    if (success) {
                        log.info("Successfully deleted object from S3 - bucket: {}, key: {}", bucketName, objectKey);
                    } else {
                        log.error("Failed to delete object from S3 - bucket: {}, key: {}, status: {}", 
                                bucketName, objectKey, response.sdkHttpResponse().statusCode());
                    }
                    return success;
                })
                .doOnError(error -> log.error("Error deleting object from S3 - bucket: {}, key: {}", 
                        bucketName, objectKey, error));
    }

    private PutObjectRequest configurePutObject(String bucketName,String objectKey) {
        return PutObjectRequest.builder()
                .bucket(bucketName)
                .key(objectKey)
                .build();
    }

}
