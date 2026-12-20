package com.property_management.print.model;

import lombok.Data;

/** 单张渲染结果：PDF 字节 + 渲染后 HTML（调试/format=html）+ 判定后的动作与单号 */
@Data
public class RenderResult {

    private byte[] pdf;
    private String html;
    /** PRINT / REPRINT */
    private String action;
    /** 单据标题（下载文件名用） */
    private String title;
    private String bizType;
    private String bizNo;
    private String templateCode;
    private PrintTemplate template;

    public boolean isReprint() {
        return "REPRINT".equals(action);
    }
}
