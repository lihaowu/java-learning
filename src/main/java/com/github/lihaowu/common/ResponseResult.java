package com.github.lihaowu.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

/**
 * 统一响应结构：code + message + data。
 * 业务错误码统一收敛到 {@link ErrorCode}。
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ResponseResult<T> {

    private Integer code;

    private String message;

    private T data;

    public ResponseResult(Integer code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public ResponseResult(Integer code, String message) {
        this(code, message, null);
    }

    public static <T> ResponseResult<T> success() {
        return new ResponseResult<>(ErrorCode.SUCCESS.getCode(), ErrorCode.SUCCESS.getMessage());
    }

    public static <T> ResponseResult<T> success(T data) {
        return new ResponseResult<>(ErrorCode.SUCCESS.getCode(), ErrorCode.SUCCESS.getMessage(), data);
    }

    public static <T> ResponseResult<T> error(ErrorCode errorCode) {
        return new ResponseResult<>(errorCode.getCode(), errorCode.getMessage());
    }

    public static <T> ResponseResult<T> error(ErrorCode errorCode, String message) {
        return new ResponseResult<>(errorCode.getCode(), message);
    }

    public static <T> ResponseResult<T> error(Integer code, String message) {
        return new ResponseResult<>(code, message);
    }

    public static <T> ResponseResult<T> error(String message) {
        return new ResponseResult<>(ErrorCode.INTERNAL_ERROR.getCode(), message);
    }
}
