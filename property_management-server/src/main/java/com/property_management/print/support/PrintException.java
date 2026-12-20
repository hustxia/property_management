package com.property_management.print.support;

/**
 * 打印业务异常：由 PrintExceptionHandler 转成 HTTP 状态 + 标准 Result JSON。
 * PDF 流式接口出错时前端按 content-type 识别 JSON 并弹出真实 msg（不是空白 PDF）。
 */
public class PrintException extends RuntimeException {

    private final int status;

    public PrintException(int status, String message) {
        super(message);
        this.status = status;
    }

    public int getStatus() {
        return status;
    }

    public static PrintException badRequest(String msg) {
        return new PrintException(400, msg);
    }

    public static PrintException forbidden(String msg) {
        return new PrintException(403, msg);
    }

    public static PrintException notFound(String msg) {
        return new PrintException(404, msg);
    }

    public static PrintException server(String msg) {
        return new PrintException(500, msg);
    }
}
