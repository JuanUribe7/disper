package co.com.redeban.sqs.sender.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SQSSenderPropertiesTest {

  @Test
  void shouldCreateSQSSenderPropertiesWithCorrectValues() {
    String region = "us-east-1";
    String queueUrl = "https://sqs.us-east-1.amazonaws.com/123456789012/my-queue";
    String endpoint = "http://localhost:4566";

    SQSSenderProperties properties = new SQSSenderProperties(region, queueUrl, endpoint);

    assertEquals(region, properties.region());
    assertEquals(queueUrl, properties.queueUrl());
    assertEquals(endpoint, properties.endpoint());
  }
}