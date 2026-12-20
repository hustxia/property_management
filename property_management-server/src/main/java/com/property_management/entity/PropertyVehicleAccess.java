package com.property_management.entity;

import java.time.LocalDateTime;
import java.time.LocalDate;

import com.baomidou.mybatisplus.annotation.TableName;
import com.property_management.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 车辆出入
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("property_vehicle_access")
public class PropertyVehicleAccess extends BaseEntity {

    // <gen:begin key="entity-fields">
    /**
     * 车牌
     */
    private String plateNo;

    /**
     * 车型
     */
    private String vehicleType;

    /**
     * 进入时间
     */
    private LocalDateTime inTime;

    /**
     * 离开时间
     */
    private LocalDateTime outTime;

    /**
     * 访客/业主类型
     */
    private Integer visitorType;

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