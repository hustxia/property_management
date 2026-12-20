package com.property_management.print.web;

import com.property_management.common.result.Result;
import com.property_management.print.support.PrintException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 打印中心专用异常处理：PDF 流式接口出错时返回 JSON（Content-Type: application/json + 真实 msg），
 * 前端 print.js 按 content-type 识别后弹出「单号不存在 / 模板已停用 / 无补打权限」等明确提示，
 * 而不是把错误 JSON 当成 PDF 打开成空白页。
 */
@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice(assignableTypes = PrintController.class)
public class PrintExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(PrintExceptionHandler.class);

    @ExceptionHandler(PrintException.class)
    public ResponseEntity<Result<Void>> handlePrint(PrintException ex) {
        HttpStatus status = switch (ex.getStatus()) {
            case 403 -> HttpStatus.FORBIDDEN;
            case 404 -> HttpStatus.NOT_FOUND;
            case 400 -> HttpStatus.BAD_REQUEST;
            default -> HttpStatus.INTERNAL_SERVER_ERROR;
        };
        return ResponseEntity.status(status).contentType(MediaType.APPLICATION_JSON)
                .body(Result.fail(ex.getStatus(), ex.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Result<Void>> handleOther(Exception ex) {
        log.error("打印中心未预期异常", ex);
        String msg = ex.getMessage() == null ? ex.getClass().getSimpleName() : ex.getMessage();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).contentType(MediaType.APPLICATION_JSON)
                .body(Result.fail(500, "打印服务异常：" + msg));
    }
}
