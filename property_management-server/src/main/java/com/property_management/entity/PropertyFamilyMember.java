package com.property_management.entity;

import java.time.LocalDate;

import com.baomidou.mybatisplus.annotation.TableName;
import com.property_management.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 家庭成员
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("property_family_member")
public class PropertyFamilyMember extends BaseEntity {

    // <gen:begin key="entity-fields">
    /**
     * 业主ID
     */
    private Long ownerId;

    /**
     * 姓名
     */
    private String name;

    /**
     * 关系
     */
    private String relation;

    /**
     * 证件号
     */
    private String idCard;

    /**
     * 是否常住
     */
    private Integer residentFlag;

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