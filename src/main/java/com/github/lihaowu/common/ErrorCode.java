package com.github.lihaowu.common;

/**
 * 统一错误码：HTTP 语义码 + 业务码。
 * 400-599 沿用 HTTP 语义；1000 以上为业务错误。
 */
public enum ErrorCode {

    SUCCESS(200, "成功"),

    BAD_REQUEST(400, "参数校验失败"),
    UNAUTHORIZED(401, "未认证或登录已过期"),
    FORBIDDEN(403, "权限不足"),
    NOT_FOUND(404, "资源不存在"),
    INTERNAL_ERROR(500, "服务器内部错误"),

    USERNAME_OR_PASSWORD_ERROR(1001, "用户名或密码错误"),
    USER_NOT_FOUND(1002, "用户不存在"),
    MAIL_SEND_FAILED(1003, "邮件发送失败"),
    KAFKA_SEND_FAILED(1004, "Kafka 消息发送失败");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
