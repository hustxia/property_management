package com.property_management.print.provider;

import com.property_management.print.model.PrintContext;
import com.property_management.print.model.PrintDoc;
import com.property_management.print.support.MoneyUpper;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * P-05 欠费催缴通知单：property_arrears + 房屋链 + 业主 + 该房屋全部欠费账单明细。
 * 明细口径：bill_status IN (0 未缴费, 2 部分缴费, 3 已逾期)；
 * 单张欠缴 = amount_due - 已收合计（部分缴费账单），通知金额 = 明细合计（无明细时取 arrears_amount）。
 */
@Component
public class ArrearsPrintProvider extends AbstractPrintProvider {

    private static final String[] DUN_STATUS = {"未催缴", "已催缴", "已缴清"};
    private static final String[] BILL_STATUS = {"未缴费", "已缴费", "部分缴费", "已逾期"};
    private static final DateTimeFormatter CN_DATE = DateTimeFormatter.ofPattern("yyyy年MM月dd日");

    @Override
    public String bizType() {
        return "ARREARS";
    }

    @Override
    public Long latestId() {
        return jdbc.queryForObject("SELECT COALESCE(MAX(id), 0) FROM property_arrears WHERE deleted = 0", Long.class);
    }

    @Override
    public PrintDoc load(long bizId, PrintContext ctx) {
        Map<String, Object> row = one("""
                SELECT a.id, a.house_id, a.arrears_amount, a.overdue_days, a.dun_count, a.dun_status, a.remark,
                       DATE_FORMAT(a.create_time, '%Y-%m-%d') AS create_date_text,
                       h.house_no, h.area, h.layout, u.unit_no, bd.building_no,
                       p.project_name, p.address AS project_address,
                       o.name AS owner_name, o.phone AS owner_phone,
                       c.company_name, c.phone AS company_phone, c.address AS company_address
                FROM property_arrears a
                JOIN property_house h ON h.id = a.house_id AND h.deleted = 0
                LEFT JOIN property_unit u ON u.id = h.unit_id
                LEFT JOIN property_building bd ON bd.id = u.building_id
                LEFT JOIN property_project p ON p.id = bd.project_id
                LEFT JOIN property_owner o ON o.id = COALESCE(NULLIF(a.owner_id, 0), h.owner_id)
                LEFT JOIN property_company c ON c.id = p.company_id
                WHERE a.id = ? AND a.deleted = 0
                """, bizId);
        if (row == null) {
            throw notFound("欠费记录");
        }
        boolean mask = settings.isMaskEnabled();
        Long houseId = row.get("house_id") == null ? null : ((Number) row.get("house_id")).longValue();

        List<Map<String, Object>> rawBills = houseId == null ? List.of() : list("""
                SELECT b.bill_period, b.amount_due, b.bill_status,
                       COALESCE((SELECT SUM(pay.amount) FROM property_payment pay WHERE pay.bill_id = b.id AND pay.deleted = 0), 0) AS paid
                FROM property_fee_bill b
                WHERE b.house_id = ? AND b.deleted = 0 AND b.bill_status IN (0, 2, 3)
                ORDER BY b.bill_period ASC, b.id ASC
                """, houseId);
        List<Map<String, Object>> billViews = new ArrayList<>();
        BigDecimal totalOwed = BigDecimal.ZERO;
        for (Map<String, Object> b : rawBills) {
            BigDecimal due = dec(b, "amount_due");
            BigDecimal paid = dec(b, "paid");
            BigDecimal owed = due.subtract(paid);
            if (owed.signum() < 0) {
                owed = BigDecimal.ZERO;
            }
            owed = owed.setScale(2, RoundingMode.HALF_UP);
            totalOwed = totalOwed.add(owed);
            Integer st = integer(b, "bill_status");
            Map<String, Object> v = new LinkedHashMap<>();
            v.put("period", s(b, "bill_period"));
            v.put("dueText", money(due));
            v.put("paidText", money(paid));
            v.put("owedText", money(owed));
            v.put("statusText", label(st, BILL_STATUS, "未知"));
            v.put("overdue", st != null && st == 3);
            billViews.add(v);
        }
        if (billViews.isEmpty()) {
            // 极端兜底：无欠费明细时按欠费台账金额出一行
            BigDecimal amt = dec(row, "arrears_amount");
            totalOwed = amt.setScale(2, RoundingMode.HALF_UP);
            Map<String, Object> v = new LinkedHashMap<>();
            v.put("period", "历史欠费合计");
            v.put("dueText", money(amt));
            v.put("paidText", "0.00");
            v.put("owedText", money(amt));
            v.put("statusText", "未缴费");
            v.put("overdue", true);
            billViews.add(v);
        }
        totalOwed = totalOwed.setScale(2, RoundingMode.HALF_UP);
        Integer dunStatus = integer(row, "dun_status");
        String deadline = ctx.getPrintedAt().plusDays(7).format(CN_DATE);
        String issueDate = ctx.getPrintedAt().format(CN_DATE);
        String projectName = s(row, "project_name");

        Map<String, Object> arrears = new LinkedHashMap<>();
        arrears.put("amountText", money(totalOwed));
        arrears.put("amountUpper", MoneyUpper.toChinese(totalOwed));
        arrears.put("overdueDays", s(row, "overdue_days"));
        arrears.put("dunCount", s(row, "dun_count"));
        arrears.put("dunStatusText", label(dunStatus, DUN_STATUS, "未催缴"));
        arrears.put("deadlineText", deadline);
        arrears.put("issueDateText", issueDate);
        arrears.put("remark", s(row, "remark"));
        arrears.put("billCount", String.valueOf(billViews.size()));

        PrintDoc doc = new PrintDoc();
        doc.setBizType(bizType());
        doc.setBizId(bizId);
        doc.setBizNo("CJ" + bizId + "-" + s(row, "house_no"));
        doc.setTitle("物业费欠费催缴通知单");
        doc.setQrContent(verifyUrl(bizType(), String.valueOf(bizId)));
        doc.setOrgName(s(row, "company_name"));
        doc.setOrgPhone(s(row, "company_phone"));
        doc.setOrgAddress(s(row, "company_address"));
        doc.put("arrears", arrears);
        doc.put("bills", billViews);
        doc.put("house", house(row));
        doc.put("owner", owner(row, mask));
        return doc;
    }
}
