package com.property_management.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.baomidou.mybatisplus.annotation.TableName;
import com.property_management.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 工单统计
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("property_ticket_stat")
public class PropertyTicketStat extends BaseEntity {

    // <gen:begin key="entity-fields">
    /**
     * 期间
     */
    private String period;

    /**
     * 类型
     */
    private String type;

    /**
     * 数量
     */
    private Integer count;

    /**
     * 及时率
     */
    private BigDecimal timelyRate;

    /**
     * 平均处理时长
     */
    private BigDecimal avgHours;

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