package com.github.lihaowu.controller;

import com.github.lihaowu.common.ResponseResult;
import com.github.lihaowu.kafka.KafkaProducerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/kafka")
public class KafkaController {

    @Autowired
    private KafkaProducerService kafkaProducerService;

    @PostMapping("/send")
    public ResponseResult<Void> send(@RequestParam(defaultValue = "java-learning-topic") String topic,
                                     @RequestParam String message) {
        kafkaProducerService.send(topic, message);
        return ResponseResult.success();
    }
}
