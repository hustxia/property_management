package com.property_management.controller;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import com.property_management.common.exception.BusinessException;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.property_management.dto.PropertyRepairPageDTO;
import com.property_management.dto.PropertyRepairSaveDTO;
import com.property_management.service.PropertyRepairService;
import com.property_management.entity.PropertyRepair;
import com.property_management.vo.PropertyRepairVO;
import com.property_management.common.result.Result;
import com.property_management.common.log.Log;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.ArrayList;
import java.util.List;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 业主报修 Controller
 */
@io.swagger.v3.oas.annotations.tags.Tag(name = "业主报修管理", description = "业主报修管理")
@RestController
@RequestMapping("/property_repair")
public class PropertyRepairController {
@Autowired
    private JdbcTemplate jdbcTemplate;


    // Service 注入无条件保留（理由见 import 区注释）
    @Autowired
    private PropertyRepairService propertyRepairService;
    @Autowired
    private com.property_management.common.util.DictTexts dictTexts;
    // <gen:begin key="controller-body">

@Operation(summary = "分页查询业主报修")
@PostMapping("/page")
public Result<Page<PropertyRepairVO>> page(@RequestBody PropertyRepairPageDTO dto) {
    Page<PropertyRepair> page = new Page<>(dto.getPageNum(), dto.getPageSize());
    LambdaQueryWrapper<PropertyRepair> wrapper = new LambdaQueryWrapper<>();
    applyFilters(wrapper, dto);
        wrapper.orderByDesc(PropertyRepair::getId);
    propertyRepairService.page(page, wrapper);
    Page<PropertyRepairVO> voPage = new Page<>();
    BeanUtils.copyProperties(page, voPage);
    List<PropertyRepairVO> records = page.getRecords().stream()
            .map(e -> {
                PropertyRepairVO vo = new PropertyRepairVO();
                BeanUtils.copyProperties(e, vo);
                return vo;
            })
            .toList();
    voPage.setRecords(records);
    return Result.ok(voPage);
}

@Operation(summary = "导出业主报修 Excel（按查询条件过滤；不传条件导出全部）")
@PostMapping("/export")
public ResponseEntity<byte[]> export(@RequestBody(required = false) PropertyRepairPageDTO query) throws IOException {
    // 复用列表页的筛选口径：导出的行必须和用户在页面上看到的一致，
    // 否则「筛出 20 条、导出 2000 条」会被当成 bug。
    LambdaQueryWrapper<PropertyRepair> wrapper = new LambdaQueryWrapper<>();
    applyFilters(wrapper, query);
    wrapper.orderByDesc(PropertyRepair::getId);
    List<PropertyRepair> rows = propertyRepairService.list(wrapper);
    try (Workbook wb = new XSSFWorkbook(); ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
        Sheet sheet = wb.createSheet("业主报修");
        Row header = sheet.createRow(0);
        header.createCell(0).setCellValue("报修单号");
        header.createCell(1).setCellValue("房屋");
        header.createCell(2).setCellValue("报修类型");
        header.createCell(3).setCellValue("描述");
        header.createCell(4).setCellValue("紧急程度");
        header.createCell(5).setCellValue("处理状态");
        header.createCell(6).setCellValue("排序");
        header.createCell(7).setCellValue("状态");
        header.createCell(8).setCellValue("备注");
        header.createCell(9).setCellValue("责任人");
        header.createCell(10).setCellValue("优先级");
        header.createCell(11).setCellValue("来源");
        header.createCell(12).setCellValue("版本");
        header.createCell(13).setCellValue("生效日期");
        header.createCell(14).setCellValue("失效日期");
        header.createCell(15).setCellValue("附件数");
        int rowIndex = 1;
        for (PropertyRepair e : rows) {
            Row row = sheet.createRow(rowIndex++);
            row.createCell(0).setCellValue(cellText(e.getRepairNo()));
            row.createCell(1).setCellValue(cellNum(e.getHouseId()));
            row.createCell(2).setCellValue(cellText(e.getRepairType()));
            row.createCell(3).setCellValue(cellText(e.getDescription()));
            row.createCell(4).setCellValue(cellNum(e.getUrgency()));
            // 字典列导出中文标签，与页面显示一致；null 写空串，不能落成字面量 "null"
            row.createCell(5).setCellValue(e.getHandleStatus() == null ? "" : dictTexts.label("sys_status", String.valueOf(e.getHandleStatus())));
            row.createCell(6).setCellValue(cellNum(e.getSort()));
            // 字典列导出中文标签，与页面显示一致；null 写空串，不能落成字面量 "null"
            row.createCell(7).setCellValue(e.getStatus() == null ? "" : dictTexts.label("sys_status", String.valueOf(e.getStatus())));
            row.createCell(8).setCellValue(cellText(e.getRemark()));
            row.createCell(9).setCellValue(cellNum(e.getOwnerId()));
            row.createCell(10).setCellValue(cellNum(e.getPriority()));
            row.createCell(11).setCellValue(cellText(e.getSource()));
            row.createCell(12).setCellValue(cellText(e.getVersion()));
            row.createCell(13).setCellValue(cellText(e.getEffectiveDate()));
            row.createCell(14).setCellValue(cellText(e.getExpireDate()));
            row.createCell(15).setCellValue(cellNum(e.getAttachmentCount()));
        }
        wb.write(bos);
        String fileName = URLEncoder.encode("业主报修.xlsx", StandardCharsets.UTF_8).replace("+", "%20");
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + fileName)
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(bos.toByteArray());
    }
}

@Operation(summary = "根据ID查询业主报修")
@GetMapping("/{id}")
public Result<PropertyRepairVO> getById(@PathVariable("id") Long id) {
    PropertyRepair entity = propertyRepairService.getById(id);
    if (entity == null) {
        return Result.ok(null);
    }
    PropertyRepairVO vo = new PropertyRepairVO();
    BeanUtils.copyProperties(entity, vo);
    return Result.ok(vo);
}

@Operation(summary = "新增业主报修")
@Log(title = "业主报修", type = "INSERT")
@PostMapping
public Result<Void> add(@Valid @RequestBody PropertyRepairSaveDTO dto) {
    PropertyRepair entity = new PropertyRepair();
    BeanUtils.copyProperties(dto, entity);
    propertyRepairService.save(entity);
    return Result.ok();
}

@Operation(summary = "修改业主报修")
@Log(title = "业主报修", type = "UPDATE")
@PutMapping
public Result<Void> update(@Valid @RequestBody PropertyRepairSaveDTO dto) {
    PropertyRepair entity = new PropertyRepair();
    BeanUtils.copyProperties(dto, entity);
    propertyRepairService.updateById(entity);
    return Result.ok();
}

@Operation(summary = "删除业主报修")
@Log(title = "业主报修", type = "DELETE")
@DeleteMapping("/{id}")
public Result<Void> delete(@PathVariable("id") Long id) {
    propertyRepairService.removeById(id);
    return Result.ok();
}
    // <codegen-polish:options>
    @Operation(summary = "关联下拉选项（通用，按 refTable 远程搜索）")
    @GetMapping("/options")
    public Result<List<Map<String, Object>>> options(@RequestParam("refTable") String refTable,
                                                    @RequestParam(value = "label", required = false) String label,
                                                    @RequestParam(value = "keyword", required = false) String keyword) {
        if (refTable == null || !refTable.matches("[A-Za-z0-9_]+")) {
            throw new BusinessException(400, "非法关联表名");
        }
        String labelCol = label == null || !label.matches("[A-Za-z0-9_]+") ? "name" : label;
        String base = "SELECT id, " + labelCol + " AS label FROM " + refTable;
        String like = keyword == null || keyword.isBlank() ? null : "%" + keyword.trim() + "%";
        int limit = like == null ? 500 : 20;
        String sql = base + " WHERE deleted = 0" + (like == null ? "" : " AND " + labelCol + " LIKE ?")
                + " ORDER BY id DESC LIMIT " + limit;
        try {
            return Result.ok(like == null ? jdbcTemplate.queryForList(sql) : jdbcTemplate.queryForList(sql, like));
        } catch (Exception e) {
            String fallback = base + (like == null ? "" : " WHERE " + labelCol + " LIKE ?")
                    + " ORDER BY id DESC LIMIT " + limit;
            return Result.ok(like == null ? jdbcTemplate.queryForList(fallback) : jdbcTemplate.queryForList(fallback, like));
        }
    }
    // <gen:end key="controller-body">

    private static String cellText(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    private static double cellNum(Object value) {
        return value instanceof Number number ? number.doubleValue() : 0D;
    }

    private static String text(Row row, Integer col) {
        if (col == null || row == null) {
            return null;
        }
        String value = cellText(row.getCell(col)).trim();
        return value.isEmpty() ? null : value;
    }
    // ===== 以下为手写区：自定义接口写在这里，重新生成不会被覆盖 =====

    /**
     * 列表与导出共用的筛选口径：两处必须走同一段代码，
     * 否则「页面筛出 20 条、导出 2000 条」会被当成 bug。
     */
    private static void applyFilters(LambdaQueryWrapper<PropertyRepair> wrapper, PropertyRepairPageDTO query) {
        if (query == null) {
            return;
        }
        if (StringUtils.hasText(query.getRepairNo())) {
            wrapper.like(PropertyRepair::getRepairNo, query.getRepairNo().trim());
        }
        if (query.getHouseId() != null) {
            wrapper.eq(PropertyRepair::getHouseId, query.getHouseId());
        }
        if (StringUtils.hasText(query.getRepairType())) {
            wrapper.eq(PropertyRepair::getRepairType, query.getRepairType().trim());
        }
        if (query.getHandleStatus() != null) {
            wrapper.eq(PropertyRepair::getHandleStatus, query.getHandleStatus());
        }
        if (query.getUrgency() != null) {
            wrapper.eq(PropertyRepair::getUrgency, query.getUrgency());
        }
        if (StringUtils.hasText(query.getSource())) {
            wrapper.eq(PropertyRepair::getSource, query.getSource().trim());
        }
        if (query.getPriority() != null) {
            wrapper.eq(PropertyRepair::getPriority, query.getPriority());
        }
        if (query.getOwnerId() != null) {
            wrapper.eq(PropertyRepair::getOwnerId, query.getOwnerId());
        }
        if (StringUtils.hasText(query.getKeyword())) {
            String kw = query.getKeyword().trim();
            wrapper.and(w -> w.like(PropertyRepair::getDescription, kw).or().like(PropertyRepair::getRemark, kw));
        }
    }

    /**
     * 受理报修：待受理（0）→ 处理中（1）。可同时指派责任人。
     */
    @Operation(summary = "受理报修（待受理 → 处理中）")
    @Log(title = "业主报修", type = "UPDATE")
    @PostMapping("/{id}/accept")
    public Result<Void> accept(@PathVariable("id") Long id,
                               @RequestBody(required = false) Map<String, Object> body) {
        PropertyRepair entity = requireRepair(id);
        int current = handleStatusOf(entity);
        if (current != 0) {
            throw new BusinessException(400, "当前状态为「" + handleStatusText(current) + "」，只有待受理的报修单可以受理");
        }
        entity.setHandleStatus(1);
        Long ownerId = longValue(body, "ownerId");
        if (ownerId != null) {
            entity.setOwnerId(ownerId);
        }
        entity.setRemark(appendRemark(entity.getRemark(), "受理", bodyText(body, "remark")));
        propertyRepairService.updateById(entity);
        return Result.ok();
    }

    /**
     * 处理完成：处理中（1）→ 待复核（2）。
     */
    @Operation(summary = "处理完成（处理中 → 待复核）")
    @Log(title = "业主报修", type = "UPDATE")
    @PostMapping("/{id}/finish")
    public Result<Void> finish(@PathVariable("id") Long id,
                               @RequestBody(required = false) Map<String, Object> body) {
        PropertyRepair entity = requireRepair(id);
        int current = handleStatusOf(entity);
        if (current != 1) {
            throw new BusinessException(400, "当前状态为「" + handleStatusText(current) + "」，只有处理中的报修单可以提交完成");
        }
        entity.setHandleStatus(2);
        entity.setRemark(appendRemark(entity.getRemark(), "处理完成", bodyText(body, "remark")));
        propertyRepairService.updateById(entity);
        return Result.ok();
    }

    /**
     * 复核：待复核（2）→ 已完成（3）；pass=false 表示复核不通过，退回处理中（1）。
     * body 未传 pass 时按通过处理（按钮默认动作是「确认完成」）。
     */
    @Operation(summary = "复核报修（待复核 → 已完成 / 退回处理中）")
    @Log(title = "业主报修", type = "UPDATE")
    @PostMapping("/{id}/review")
    public Result<Void> review(@PathVariable("id") Long id,
                               @RequestBody(required = false) Map<String, Object> body) {
        PropertyRepair entity = requireRepair(id);
        int current = handleStatusOf(entity);
        if (current != 2) {
            throw new BusinessException(400, "当前状态为「" + handleStatusText(current) + "」，只有待复核的报修单可以复核");
        }
        Object passFlag = body == null ? null : body.get("pass");
        boolean pass = !(passFlag instanceof Boolean b && !b)
                && !(passFlag instanceof String s && "false".equalsIgnoreCase(s.trim()));
        entity.setHandleStatus(pass ? 3 : 1);
        entity.setRemark(appendRemark(entity.getRemark(), pass ? "复核通过" : "复核退回", bodyText(body, "remark")));
        propertyRepairService.updateById(entity);
        return Result.ok();
    }

    private PropertyRepair requireRepair(Long id) {
        PropertyRepair entity = id == null ? null : propertyRepairService.getById(id);
        if (entity == null) {
            throw new BusinessException(400, "报修单不存在或已删除");
        }
        return entity;
    }

    /** 历史数据 handle_status 可能为 null，按「待受理」对待，避免老数据卡在流转之外 */
    private static int handleStatusOf(PropertyRepair entity) {
        return entity.getHandleStatus() == null ? 0 : entity.getHandleStatus();
    }

    private static String handleStatusText(int handleStatus) {
        return switch (handleStatus) {
            case 0 -> "待受理";
            case 1 -> "处理中";
            case 2 -> "待复核";
            case 3 -> "已完成";
            default -> "未知状态";
        };
    }

    /** 流转痕迹写进备注尾部，形如「[受理 2026-12-20 10:31 管理员] xxx」；超长截断到列宽 512 */
    private static String appendRemark(String oldRemark, String action, String extra) {
        String stamp = LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        String operator = com.property_management.common.context.UserContext.getUsername();
        String line = "[" + action + " " + stamp + (operator == null || operator.isBlank() ? "" : " " + operator) + "]"
                + (extra == null || extra.isBlank() ? "" : " " + extra.trim());
        String merged = oldRemark == null || oldRemark.isBlank() ? line : oldRemark.trim() + "\n" + line;
        return merged.length() > 512 ? merged.substring(merged.length() - 512) : merged;
    }

    private static Long longValue(Map<String, Object> body, String key) {
        Object value = body == null ? null : body.get(key);
        if (value instanceof Number number) {
            return number.longValue();
        }
        if (value instanceof String text && text.trim().matches("\\d+")) {
            return Long.valueOf(text.trim());
        }
        return null;
    }

    private static String bodyText(Map<String, Object> body, String key) {
        Object value = body == null ? null : body.get(key);
        return value == null ? null : String.valueOf(value);
    }
}