package com.property_management.print.provider;

import com.property_management.print.model.PrintContext;
import com.property_management.print.model.PrintDoc;
import com.property_management.print.support.MoneyUpper;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * P-02 缴费收据（客户联 / 记账联）：property_payment + 账单 + 房屋链 + 业主。
 * 已打印过的收据再次打印判为「补打」（reprintAware=true，由渲染服务结合 print_log 判定）。
 */
@Component
public class PaymentPrintProvider extends AbstractPrintProvider {

    private static final String[] PAY_METHOD = {"现金", "微信", "支付宝", "银行转账"};

    @Override
    public String bizType() {
        return "PAYMENT";
    }

    @Override
    public Long latestId() {
        return jdbc.queryForObject("SELECT COALESCE(MAX(id), 0) FROM property_payment WHERE deleted = 0", Long.class);
    }

    @Override
    public PrintDoc load(long bizId, PrintContext ctx) {
        Map<String, Object> row = one("""
                SELECT pay.id, pay.serial_no, pay.amount, pay.pay_method, pay.remark,
                       DATE_FORMAT(pay.pay_time, '%Y-%m-%d %H:%i') AS pay_time_text,
                       DATE_FORMAT(pay.pay_time, '%Y年%m月%d日') AS pay_date_cn,
                       b.bill_no, b.bill_period, b.bill_status,
                       fi.item_name, h.house_no, h.area, h.layout, u.unit_no, bd.building_no,
                       p.project_name, p.address AS project_address,
                       o.name AS owner_name, o.phone AS owner_phone,
                       c.company_name, c.phone AS company_phone, c.address AS company_address
                FROM property_payment pay
                LEFT JOIN property_fee_bill b ON b.id = pay.bill_id
                LEFT JOIN property_house h ON h.id = b.house_id
                LEFT JOIN property_unit u ON u.id = h.unit_id
                LEFT JOIN property_building bd ON bd.id = u.building_id
                LEFT JOIN property_project p ON p.id = bd.project_id
                LEFT JOIN property_owner o ON o.id = COALESCE(NULLIF(pay.owner_id, 0), b.owner_id, h.owner_id)
                LEFT JOIN property_company c ON c.id = p.company_id
                LEFT JOIN property_fee_item fi ON fi.id = b.fee_item_id
                WHERE pay.id = ? AND pay.deleted = 0
                """, bizId);
        if (row == null) {
            throw notFound("收款记录");
        }
        boolean mask = settings.isMaskEnabled();
        BigDecimal amount = dec(row, "amount");
        String serialNo = s(row, "serial_no");

        Map<String, Object> pay = new LinkedHashMap<>();
        pay.put("serialNo", serialNo);
        pay.put("amountText", money(amount));
        pay.put("amountUpper", MoneyUpper.toChinese(amount));
        pay.put("payMethodText", label(integer(row, "pay_method"), PAY_METHOD, "其他"));
        pay.put("payMethodCode", integer(row, "pay_method"));
        pay.put("payTimeText", s(row, "pay_time_text"));
        pay.put("payDateCn", s(row, "pay_date_cn"));
        pay.put("remark", s(row, "remark"));

        Map<String, Object> bill = new LinkedHashMap<>();
        bill.put("billNo", s(row, "bill_no"));
        bill.put("billPeriod", s(row, "bill_period"));
        bill.put("itemName", s(row, "item_name"));

        PrintDoc doc = new PrintDoc();
        doc.setBizType(bizType());
        doc.setBizId(bizId);
        doc.setBizNo(serialNo);
        doc.setTitle("物业费收款收据");
        doc.setQrContent(verifyUrl(bizType(), serialNo));
        doc.setOrgName(s(row, "company_name"));
        doc.setOrgPhone(s(row, "company_phone"));
        doc.setOrgAddress(s(row, "company_address"));
        doc.setReprintAware(true);
        doc.put("pay", pay);
        doc.put("bill", bill);
        doc.put("house", house(row));
        doc.put("owner", owner(row, mask));
        return doc;
    }
}
