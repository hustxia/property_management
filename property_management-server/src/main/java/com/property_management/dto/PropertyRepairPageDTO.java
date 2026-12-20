package com.property_management.dto;

import java.time.LocalDate;

import com.property_management.common.page.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 业主报修分页查询 DTO
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class PropertyRepairPageDTO extends PageQuery {

    // <gen:begin key="dto-fields">
    // <gen:end key="dto-fields">
    // ===== 以下为手写区：写在 gen:end 之后的内容，重新生成不会被覆盖 =====

    /** 报修单号（模糊） */
    private String repairNo;

    /** 房屋ID */
    private Long houseId;

    /** 报修类型 */
    private String repairType;

    /** 处理状态：0待受理 1处理中 2待复核 3已完成 */
    private Integer handleStatus;

    /** 紧急程度：0普通 1较急 2紧急 */
    private Integer urgency;

    /** 来源 */
    private String source;

    /** 优先级：0低 1中 2高 3紧急 */
    private Integer priority;

    /** 责任人ID */
    private Long ownerId;

    /** 关键字：描述/备注模糊匹配 */
    private String keyword;
}