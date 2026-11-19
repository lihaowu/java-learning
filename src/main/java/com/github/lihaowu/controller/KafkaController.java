package com.github.lihaowu.controller;

import com.github.lihaowu.common.ResponseResult;
import com.github.lihaowu.service.KafkaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Kafka", description = "Kafka 消息发送示例")
@RestController
@RequestMapping("/kafka")
public class KafkaController {

    private final KafkaService kafkaService;

    public KafkaController(KafkaService kafkaService) {
        this.kafkaService = kafkaService;
    }

    @Operation(summary = "发送 Kafka 消息")
    @PostMapping("/send")
    public ResponseResult<Void> send(@RequestParam(defaultValue = "java-learning-topic") String topic,
                                     @RequestParam String message) {
        kafkaService.send(topic, message);
        return ResponseResult.success();
    }
}
