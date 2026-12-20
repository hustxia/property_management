package com.property_management.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.Size;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 物业公司档案保存 DTO（新增/修改）
 */
@Data
public class PropertyCompanySaveDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    // <gen:begin key="dto-fields">
    /**
     * 主键，新增时为空
     */
    private Long id;

    @Size(max = 128, message = "公司名称长度不能超过128")
    private String companyName;
    @Size(max = 64, message = "资质等级长度不能超过64")
    private String qualification;
    @Size(max = 64, message = "统一社会信用代码长度不能超过64")
    private String creditCode;
    @Size(max = 64, message = "法人代表长度不能超过64")
    private String legalPerson;
    @Size(max = 64, message = "联系人长度不能超过64")
    private String contact;
    @Size(max = 20, message = "联系电话长度不能超过20")
    private String phone;
    @Size(max = 255, message = "公司地址长度不能超过255")
    private String address;
    @Size(max = 512, message = "服务范围长度不能超过512")
    private String serviceScope;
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