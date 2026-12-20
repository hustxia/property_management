package com.property_management.print.model;

import lombok.Data;

import java.util.List;

/** 批量打印请求 */
@Data
public class BatchPrintRequest {

    private String templateCode;
    private List<Long> bizIds;
    /** 份数（记录到日志，默认取模板联数） */
    private Integer copies;
    /** 是否强制异步（>50 张自动异步，不传或 false 时按阈值判定） */
    private Boolean async;
}
