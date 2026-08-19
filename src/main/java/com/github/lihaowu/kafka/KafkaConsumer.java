package com.github.lihaowu.kafka;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Component
public class KafkaConsumer {

    @KafkaListener(topics = "java-learning-topic", groupId = "${spring.kafka.consumer.group-id}")
    public void listen(String message, Acknowledgment acknowledgment) {
        System.out.println("Kafka 收到消息: " + message);
        acknowledgment.acknowledge();
    }
}
