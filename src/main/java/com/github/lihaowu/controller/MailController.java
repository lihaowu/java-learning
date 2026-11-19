package com.github.lihaowu.controller;

import com.github.lihaowu.common.ErrorCode;
import com.github.lihaowu.common.ResponseResult;
import com.github.lihaowu.exception.BusinessException;
import com.github.lihaowu.service.MailService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "邮件", description = "JavaMail 发送示例")
@RestController
@RequestMapping("/mail")
public class MailController {

    private final MailService mailService;

    public MailController(MailService mailService) {
        this.mailService = mailService;
    }

    @Operation(summary = "发送简单文本邮件")
    @PostMapping("/send")
    public ResponseResult<Void> send(@RequestParam String to,
                                     @RequestParam String subject,
                                     @RequestParam String content) {
        try {
            mailService.sendSimpleMail(to, subject, content);
            return ResponseResult.success();
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.MAIL_SEND_FAILED, "发送失败: " + e.getMessage());
        }
    }
}
