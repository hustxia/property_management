package com.property_management.print.provider;

import com.property_management.print.model.PrintContext;
import com.property_management.print.model.PrintDoc;
import com.property_management.print.support.MoneyUpper;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * P-01 物业费账单 / 缴费通知单：property_fee_bill + 房屋链 + 业主 + 费项 + 项目物业公司。
 */
@Component
public class FeeBillPrintProvider extends AbstractPrintProvider {

    private static final String[] BILL_STATUS = {"未缴费", "已缴费", "部分缴费", "已逾期"};

    @Override
    public String bizType() {
        return "FEE_BILL";
    }

    @Override
    public Long latestId() {
        return jdbc.queryForObject("SELECT COALESCE(MAX(id), 0) FROM property_fee_bill WHERE deleted = 0", Long.class);
    }

    @Override
    public PrintDoc load(long bizId, PrintContext ctx) {
        Map<String, Object> row = one("""
                SELECT b.id, b.bill_no, b.bill_period, b.amount_due, b.bill_status,
                       fi.item_name, fi.billing_cycle, fi.unit_price,
                       h.house_no, h.area, h.layout, u.unit_no, bd.building_no,
                       p.project_name, p.address AS project_address,
                       o.name AS owner_name, o.phone AS owner_phone,
                       c.company_name, c.phone AS company_phone, c.address AS company_address
                FROM property_fee_bill b
                JOIN property_house h ON h.id = b.house_id AND h.deleted = 0
                LEFT JOIN property_unit u ON u.id = h.unit_id
                LEFT JOIN property_building bd ON bd.id = u.building_id
                LEFT JOIN property_project p ON p.id = bd.project_id
                LEFT JOIN property_owner o ON o.id = COALESCE(NULLIF(b.owner_id, 0), h.owner_id)
                LEFT JOIN property_company c ON c.id = p.company_id
                LEFT JOIN property_fee_item fi ON fi.id = b.fee_item_id
                WHERE b.id = ? AND b.deleted = 0
                """, bizId);
        if (row == null) {
            throw notFound("物业费账单");
        }
        boolean mask = settings.isMaskEnabled();
        BigDecimal amount = dec(row, "amount_due");
        String billNo = s(row, "bill_no");
        String period = s(row, "bill_period");

        Map<String, Object> bill = new LinkedHashMap<>();
        bill.put("billNo", billNo);
        bill.put("billPeriod", period);
        bill.put("itemName", s(row, "item_name"));
        bill.put("billingCycle", s(row, "billing_cycle"));
        bill.put("unitPriceText", areaText(dec(row, "unit_price")));
        bill.put("amountText", money(amount));
        bill.put("amountUpper", MoneyUpper.toChinese(amount));
        bill.put("statusText", label(integer(row, "bill_status"), BILL_STATUS, "未知"));
        bill.put("overdue", integer(row, "bill_status") != null && integer(row, "bill_status") == 3);
        bill.put("payDeadline", s(row, "bill_period") + " 账单自出具之日起 15 日内");

        PrintDoc doc = new PrintDoc();
        doc.setBizType(bizType());
        doc.setBizId(bizId);
        doc.setBizNo(billNo);
        doc.setTitle("物业费缴费通知单");
        doc.setQrContent(verifyUrl(bizType(), billNo));
        doc.setOrgName(s(row, "company_name"));
        doc.setOrgPhone(s(row, "company_phone"));
        doc.setOrgAddress(s(row, "company_address"));
        doc.put("bill", bill);
        doc.put("house", house(row));
        doc.put("owner", owner(row, mask));
        doc.put("issueDateText", String.format("%1$tY年%1$tm月%1$td日", ctx.getPrintedAt()));
        return doc;
    }
}
