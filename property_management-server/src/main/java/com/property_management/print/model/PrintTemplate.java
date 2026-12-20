package com.property_management.print.model;

import lombok.Data;

import java.io.Serializable;

/** print_template 行 */
@Data
public class PrintTemplate implements Serializable {

    private Long id;
    private String templateCode;
    private String templateName;
    private String bizType;
    private String paperSize;
    private String orientation;
    private Integer widthMm;
    private Integer heightMm;
    private String marginMm;
    private String engine;
    private String htmlContent;
    private String cssContent;
    private Integer copies;
    private String copyLabels;
    private Integer isDefault;
    private Integer version;
    private Integer status;
    private String remark;
}
