package com.github.lihaowu.exception;

import com.github.lihaowu.common.ResponseResult;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理：把校验错误、认证失败等转成统一响应结构 ResponseResult。
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseResult<Void> handleValidation(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(FieldError::getDefaultMessage)
                .orElse("参数校验失败");
        return ResponseResult.error(400, message);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseResult<Void> handleBadCredentials(BadCredentialsException e) {
        return ResponseResult.error(401, "用户名或密码错误");
    }

    @ExceptionHandler(Exception.class)
    public ResponseResult<Void> handleException(Exception e) {
        return ResponseResult.error(500, "服务器内部错误: " + e.getMessage());
    }
}
