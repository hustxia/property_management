package com.property_management.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.baomidou.mybatisplus.annotation.TableName;
import com.property_management.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 能耗统计
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("property_energy_stat")
public class PropertyEnergyStat extends BaseEntity {

    // <gen:begin key="entity-fields">
    /**
     * 项目ID
     */
    private Long projectId;

    /**
     * 能源类型
     */
    private String energyType;

    /**
     * 用量
     */
    private BigDecimal usageAmount;

    /**
     * 费用
     */
    private BigDecimal cost;

    /**
     * 同比
     */
    private BigDecimal yoy;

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