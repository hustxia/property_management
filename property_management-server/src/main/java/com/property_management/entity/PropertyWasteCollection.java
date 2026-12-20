package com.property_management.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDate;

import com.baomidou.mybatisplus.annotation.TableName;
import com.property_management.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 垃圾清运
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("property_waste_collection")
public class PropertyWasteCollection extends BaseEntity {

    // <gen:begin key="entity-fields">
    /**
     * 清运点
     */
    private String point;

    /**
     * 频次
     */
    private String frequency;

    /**
     * 清运时间
     */
    private LocalDateTime collectTime;

    /**
     * 清运量
     */
    private BigDecimal amount;

    /**
     * 责任人
     */
    private String responsible;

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
     * 来源
     */
    private String source;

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