package com.property_management.entity;

import java.time.LocalDate;

import com.baomidou.mybatisplus.annotation.TableName;
import com.property_management.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 车位台账
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("property_parking_ledger")
public class PropertyParkingLedger extends BaseEntity {

    // <gen:begin key="entity-fields">
    /**
     * 车位ID
     */
    private Long parkingId;

    /**
     * 租售状态
     */
    private Integer leaseStatus;

    /**
     * 使用人ID
     */
    private Long userId;

    /**
     * 到期日
     */
    private LocalDate expireDate;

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
     * 附件数
     */
    private Integer attachmentCount;

    // <gen:end key="entity-fields">
    // ===== 以下为手写区：写在 gen:end 之后的内容，重新生成不会被覆盖 =====
}