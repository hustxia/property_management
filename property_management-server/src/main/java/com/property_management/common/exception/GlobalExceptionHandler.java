package com.property_management.common.exception;

import com.property_management.common.result.Result;
import com.property_management.common.result.ResultCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 全局异常兜底
 *
 * <p>V6.7 唯一性校验对齐：code=400 的业务异常返回真实 HTTP 400
 * （前端 axios 走 error 分支，能按 {@code e.response.data} 做字段级提示），
 * 冲突字段名经 {@code data.field} 下发；其余错误码维持 HTTP 200 + body code 的既有契约，
 * 不扩大影响面。
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Result<Map<String, Object>>> handleBusinessException(BusinessException ex) {
        log.warn("业务异常: code={}, msg={}", ex.getCode(), ex.getMessage());
        Result<Map<String, Object>> body = Result.fail(ex.getCode(), ex.getMessage());
        if (ex.getField() != null && !ex.getField().isBlank()) {
            Map<String, Object> data = new LinkedHashMap<>();
            data.put("field", ex.getField());
            body.setData(data);
        }
        if (ex.getCode() == 400) {
            return ResponseEntity.badRequest().body(body);
        }
        return ResponseEntity.ok().body(body);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleValidException(MethodArgumentNotValidException ex) {
        String msg = ex.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(e -> e.getField() + ":" + e.getDefaultMessage())
                .orElse(ResultCode.PARAM_ERROR.getMsg());
        log.warn("参数校验失败: {}", msg);
        return Result.fail(ResultCode.PARAM_ERROR.getCode(), msg);
    }

    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception ex) {
        log.error("系统异常", ex);
        return Result.fail(ResultCode.FAIL);
    }
}
