package com.property_management.entity;

import java.time.LocalDate;

import com.baomidou.mybatisplus.annotation.TableName;
import com.property_management.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 维修工单
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("property_repair_order")
public class PropertyRepairOrder extends BaseEntity {

    // <gen:begin key="entity-fields">
    /**
     * 工单号
     */
    private String orderNo;

    /**
     * 来源
     */
    private Integer source;

    /**
     * 故障描述
     */
    private String faultDesc;

    /**
     * 派工对象
     */
    private String assignee;

    /**
     * 完成状态
     */
    private Integer finishStatus;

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