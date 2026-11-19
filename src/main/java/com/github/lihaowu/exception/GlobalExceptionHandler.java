package com.github.lihaowu.exception;

import com.github.lihaowu.common.ErrorCode;
import com.github.lihaowu.common.ResponseResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理：把校验错误、认证失败、权限不足、业务异常等统一转换为 {@link ResponseResult}，
 * 并让 HTTP 状态码与业务码保持一致（4xx/5xx）；业务错误码（1000+）保持 HTTP 200。
 * <p>Spring 的 {@link ErrorResponse}（如 NoResourceFoundException、415、405 等）
 * 保留其原始状态码，避免 404 被兜底成 500。</p>
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ResponseResult<Void>> handleBusiness(BusinessException e) {
        log.warn("业务异常: code={}, message={}", e.getErrorCode().getCode(), e.getMessage());
        return build(e.getErrorCode(), e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ResponseResult<Void>> handleValidation(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(FieldError::getDefaultMessage)
                .orElse(ErrorCode.BAD_REQUEST.getMessage());
        return build(ErrorCode.BAD_REQUEST, message);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ResponseResult<Void>> handleBadCredentials(BadCredentialsException e) {
        return build(ErrorCode.UNAUTHORIZED, ErrorCode.USERNAME_OR_PASSWORD_ERROR.getMessage());
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ResponseResult<Void>> handleAuthentication(AuthenticationException e) {
        return build(ErrorCode.UNAUTHORIZED, ErrorCode.UNAUTHORIZED.getMessage());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ResponseResult<Void>> handleAccessDenied(AccessDeniedException e) {
        return build(ErrorCode.FORBIDDEN, ErrorCode.FORBIDDEN.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ResponseResult<Void>> handleException(Exception e) {
        if (e instanceof ErrorResponse errorResponse) {
            HttpStatus status = HttpStatus.resolve(errorResponse.getStatusCode().value());
            if (status != null && status.isError()) {
                String detail = errorResponse.getBody() != null
                        ? errorResponse.getBody().getDetail()
                        : e.getMessage();
                if (status == HttpStatus.NOT_FOUND) {
                    log.debug("资源不存在: {}", detail);
                } else {
                    log.warn("请求异常: status={}, detail={}", status.value(), detail);
                }
                return ResponseEntity.status(status)
                        .body(ResponseResult.error(status.value(),
                                detail != null ? detail : status.getReasonPhrase()));
            }
        }
        log.error("未处理异常", e);
        return build(ErrorCode.INTERNAL_ERROR, ErrorCode.INTERNAL_ERROR.getMessage());
    }

    private ResponseEntity<ResponseResult<Void>> build(ErrorCode errorCode, String message) {
        HttpStatus status = errorCode.getCode() >= 400 && errorCode.getCode() <= 599
                ? HttpStatus.valueOf(errorCode.getCode())
                : HttpStatus.OK;
        return ResponseEntity.status(status).body(ResponseResult.error(errorCode, message));
    }
}
