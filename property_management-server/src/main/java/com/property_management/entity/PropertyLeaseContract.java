package com.property_management.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.baomidou.mybatisplus.annotation.TableName;
import com.property_management.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 租赁合同
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("property_lease_contract")
public class PropertyLeaseContract extends BaseEntity {

    // <gen:begin key="entity-fields">
    /**
     * 合同编号
     */
    private String contractNo;

    /**
     * 出租方
     */
    private String lessor;

    /**
     * 承租方
     */
    private String lessee;

    /**
     * 租期开始
     */
    private LocalDate startDate;

    /**
     * 租期结束
     */
    private LocalDate endDate;

    /**
     * 租金
     */
    private BigDecimal rent;

    /**
     * 押金
     */
    private BigDecimal deposit;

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