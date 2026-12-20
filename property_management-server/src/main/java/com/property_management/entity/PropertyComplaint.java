package com.property_management.entity;

import java.time.LocalDate;

import com.baomidou.mybatisplus.annotation.TableName;
import com.property_management.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 投诉建议
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("property_complaint")
public class PropertyComplaint extends BaseEntity {

    // <gen:begin key="entity-fields">
    /**
     * 投诉编号
     */
    private String complaintNo;

    /**
     * 来源
     */
    private Integer source;

    /**
     * 内容
     */
    private String content;

    /**
     * 受理人
     */
    private String handler;

    /**
     * 处理结果
     */
    private String result;

    /**
     * 满意度
     */
    private Integer satisfaction;

    /**
     * 排序
     */
    private Integer sort;

    /**
     * 状态
     */
    private Integer status;

    /**
     * 备注
     */
    private String remark;

    /**
     * 责任人ID
     */
    private Long ownerId;

    /**
     * 优先级
     */
    private Integer priority;

    /**
     * 版本
     */
    private String version;

    /**
     * 生效日期
     */
    private LocalDate effectiveDate;

    /**
     * 失效日期
     */
    private LocalDate expireDate;

    /**
     * 附件数
     */
    private Integer attachmentCount;

    // <gen:end key="entity-fields">
    // ===== 以下为手写区：写在 gen:end 之后的内容，重新生成不会被覆盖 =====
}