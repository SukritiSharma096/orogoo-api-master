package com.tuespotsolutions.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;


import java.util.concurrent.CompletableFuture;

@Service
public class KafkaProducerService {

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Value("${email.kafka.topic}")
    private String topic;

    public void sendEmailList(String emailJsonList) {

        CompletableFuture<SendResult<String, String>> send = this.kafkaTemplate.send(topic, emailJsonList);
        send.thenAccept(result -> {
            System.out.println("Message sent successfully to Kafka topic: " + result.getRecordMetadata().topic() +
                    " at offset: " + result.getRecordMetadata().offset());
        });
        send.exceptionally(ex -> {
            System.err.println("Failed to send message to Kafka. Error: " + ex.getMessage());
            return null;
        });
    }
}
