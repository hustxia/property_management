package com.property_management.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.baomidou.mybatisplus.annotation.TableName;
import com.property_management.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 收费统计
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("property_fee_stat")
public class PropertyFeeStat extends BaseEntity {

    // <gen:begin key="entity-fields">
    /**
     * 账期
     */
    private String period;

    /**
     * 项目ID
     */
    private Long projectId;

    /**
     * 应收金额
     */
    private BigDecimal amountDue;

    /**
     * 实收金额
     */
    private BigDecimal amountPaid;

    /**
     * 欠费金额
     */
    private BigDecimal arrears;

    /**
     * 收缴率
     */
    private BigDecimal collectionRate;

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