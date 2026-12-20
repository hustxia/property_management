package com.property_management.entity;

import java.time.LocalDate;

import com.baomidou.mybatisplus.annotation.TableName;
import com.property_management.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 设备台账
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("property_equipment")
public class PropertyEquipment extends BaseEntity {

    // <gen:begin key="entity-fields">
    /**
     * 设备编号
     */
    private String equipmentNo;

    /**
     * 设备名称
     */
    private String name;

    /**
     * 型号
     */
    private String model;

    /**
     * 安装位置
     */
    private String location;

    /**
     * 投用日期
     */
    private LocalDate useDate;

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