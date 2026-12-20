package com.property_management.print.model;

import lombok.Data;

import java.time.LocalDateTime;

/** 打印上下文：操作人、客户端 IP、打印时刻、系统对外访问地址（二维码用） */
@Data
public class PrintContext {

    private String operator;
    private String clientIp;
    private LocalDateTime printedAt;
    private String appUrl;

    public static PrintContext of(String operator, String clientIp) {
        PrintContext ctx = new PrintContext();
        ctx.operator = operator == null || operator.isBlank() ? "system" : operator;
        ctx.clientIp = clientIp == null ? "" : clientIp;
        ctx.printedAt = LocalDateTime.now();
        return ctx;
    }
}
