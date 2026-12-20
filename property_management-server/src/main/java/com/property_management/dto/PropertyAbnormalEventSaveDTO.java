package com.property_management.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.Size;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 异常事件保存 DTO（新增/修改）
 */
@Data
public class PropertyAbnormalEventSaveDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    // <gen:begin key="dto-fields">
    /**
     * 主键，新增时为空
     */
    private Long id;

    @Size(max = 64, message = "事件类型长度不能超过64")
    private String eventType;
    @Size(max = 128, message = "位置长度不能超过128")
    private String location;
    @Size(max = 512, message = "描述长度不能超过512")
    private String description;
    @Size(max = 64, message = "处置人长度不能超过64")
    private String handler;
    @Size(max = 512, message = "处置结果长度不能超过512")
    private String result;
    private Integer sort;
    private Integer status;
    @Size(max = 512, message = "备注长度不能超过512")
    private String remark;
    private Long ownerId;
    private Integer priority;
    @Size(max = 64, message = "来源长度不能超过64")
    private String source;
    @Size(max = 32, message = "版本长度不能超过32")
    private String version;
    private LocalDate effectiveDate;
    private LocalDate expireDate;
    private Integer attachmentCount;
    // <gen:end key="dto-fields">
    // ===== 以下为手写区：写在 gen:end 之后的内容，重新生成不会被覆盖 =====
}