package com.property_management.print.provider;

import com.property_management.print.model.PrintContext;
import com.property_management.print.model.PrintDoc;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * P-03 报修派工单（存根联 / 客户联）：property_repair + 房屋链 + 业主。
 * 派生字段：期望上门时间 = 报修时间 + 1 天；承办部门默认工程维修部；受理人 = 当前操作人。
 */
@Component
public class RepairPrintProvider extends AbstractPrintProvider {

    private static final String[] URGENCY = {"普通", "较急", "紧急"};
    private static final String[] HANDLE_STATUS = {"待受理", "处理中", "待复核", "已完成"};

    @Override
    public String bizType() {
        return "REPAIR";
    }

    @Override
    public Long latestId() {
        return jdbc.queryForObject("SELECT COALESCE(MAX(id), 0) FROM property_repair WHERE deleted = 0", Long.class);
    }

    @Override
    public PrintDoc load(long bizId, PrintContext ctx) {
        Map<String, Object> row = one("""
                SELECT r.id, r.repair_no, r.repair_type, r.description, r.urgency, r.handle_status, r.remark,
                       DATE_FORMAT(r.create_time, '%Y-%m-%d %H:%i') AS create_time_text,
                       DATE_FORMAT(DATE_ADD(r.create_time, INTERVAL 1 DAY), '%Y-%m-%d') AS expect_date_text,
                       DATE_FORMAT(DATE_ADD(r.create_time, INTERVAL 1 DAY), '%Y-%m-%d %H:%i') AS expect_time_text,
                       h.house_no, h.area, h.layout, u.unit_no, bd.building_no,
                       p.project_name, p.address AS project_address,
                       o.name AS owner_name, o.phone AS owner_phone,
                       c.company_name, c.phone AS company_phone, c.address AS company_address
                FROM property_repair r
                JOIN property_house h ON h.id = r.house_id AND h.deleted = 0
                LEFT JOIN property_unit u ON u.id = h.unit_id
                LEFT JOIN property_building bd ON bd.id = u.building_id
                LEFT JOIN property_project p ON p.id = bd.project_id
                LEFT JOIN property_owner o ON o.id = COALESCE(NULLIF(r.owner_id, 0), h.owner_id)
                LEFT JOIN property_company c ON c.id = p.company_id
                WHERE r.id = ? AND r.deleted = 0
                """, bizId);
        if (row == null) {
            throw notFound("报修记录");
        }
        boolean mask = settings.isMaskEnabled();
        String repairNo = s(row, "repair_no");
        Integer urgency = integer(row, "urgency");
        Integer status = integer(row, "handle_status");

        Map<String, Object> repair = new LinkedHashMap<>();
        repair.put("repairNo", repairNo);
        repair.put("repairType", s(row, "repair_type"));
        repair.put("description", s(row, "description"));
        repair.put("urgencyText", label(urgency, URGENCY, "普通"));
        repair.put("urgent", urgency != null && urgency >= 2);
        repair.put("statusText", label(status, HANDLE_STATUS, "待受理"));
        repair.put("createTimeText", s(row, "create_time_text"));
        repair.put("expectDateText", s(row, "expect_date_text"));
        repair.put("expectTimeText", s(row, "expect_time_text"));
        repair.put("dept", "工程维修部");
        repair.put("acceptor", ctx.getOperator());
        repair.put("remark", s(row, "remark"));

        PrintDoc doc = new PrintDoc();
        doc.setBizType(bizType());
        doc.setBizId(bizId);
        doc.setBizNo(repairNo);
        doc.setTitle("报修派工单");
        doc.setQrContent(verifyUrl(bizType(), repairNo));
        doc.setOrgName(s(row, "company_name"));
        doc.setOrgPhone(s(row, "company_phone"));
        doc.setOrgAddress(s(row, "company_address"));
        doc.put("repair", repair);
        doc.put("house", house(row));
        doc.put("owner", owner(row, mask));
        return doc;
    }
}
