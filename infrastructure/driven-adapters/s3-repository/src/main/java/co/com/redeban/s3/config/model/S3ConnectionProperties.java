package co.com.redeban.s3.config.model;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "adapter.s3")
public record S3ConnectionProperties(
        String endpoint,
        String region,
        String bucketName) {
}
