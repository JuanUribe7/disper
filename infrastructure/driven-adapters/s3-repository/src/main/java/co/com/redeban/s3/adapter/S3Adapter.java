package co.com.redeban.s3.adapter;

import org.springframework.stereotype.Repository;
import co.com.redeban.s3.operations.S3Operations;
import lombok.AllArgsConstructor;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;

@Repository
@AllArgsConstructor
public class S3Adapter  {

   private final S3Operations s3Operations;
   
   public Mono<String> downloadCsvFile(String bucketName, String objectKey) {
       return s3Operations.getObject(bucketName, objectKey)
           .map(byteBuffer -> StandardCharsets.UTF_8.decode(byteBuffer).toString())
           .reduce(String::concat);
   }
}
