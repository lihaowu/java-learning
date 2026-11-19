package com.github.lihaowu.service;

/**
 * Kafka 消息发送业务。
 */
public interface KafkaService {

    void send(String topic, String message);
}
