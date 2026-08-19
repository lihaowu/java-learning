package com.github.lihaowu.controller;

import com.github.lihaowu.common.ResponseResult;
import com.github.lihaowu.service.MailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/mail")
public class MailController {

    @Autowired
    private MailService mailService;

    @PostMapping("/send")
    public ResponseResult<Void> send(@RequestParam String to,
                                     @RequestParam String subject,
                                     @RequestParam String content) {
        try {
            mailService.sendSimpleMail(to, subject, content);
            return ResponseResult.success();
        } catch (Exception e) {
            return ResponseResult.error("发送失败: " + e.getMessage());
        }
    }
}
