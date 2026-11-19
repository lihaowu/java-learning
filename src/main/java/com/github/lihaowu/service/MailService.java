package com.github.lihaowu.service;

/**
 * 邮件业务。
 */
public interface MailService {

    void sendSimpleMail(String to, String subject, String content);
}
