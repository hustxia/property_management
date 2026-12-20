package com.property_management.print.provider;

import com.property_management.print.model.PrintContext;
import com.property_management.print.model.PrintDoc;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * P-04 服务工单处理单：property_service_ticket（无房屋/业主关联，受理人=当前操作人）。
 */
@Component
public class TicketPrintProvider extends AbstractPrintProvider {

    private static final String[] SOURCE = {"电话", "网络", "现场"};
    private static final String[] HANDLE_STATUS = {"待受理", "处理中", "待复核", "已完成"};

    @Override
    public String bizType() {
        return "TICKET";
    }

    @Override
    public Long latestId() {
        return jdbc.queryForObject("SELECT COALESCE(MAX(id), 0) FROM property_service_ticket WHERE deleted = 0", Long.class);
    }

    @Override
    public PrintDoc load(long bizId, PrintContext ctx) {
        Map<String, Object> row = one("""
                SELECT t.id, t.ticket_no, t.source, t.type, t.content, t.handle_status, t.remark,
                       DATE_FORMAT(t.create_time, '%Y-%m-%d %H:%i') AS create_time_text,
                       DATE_FORMAT(t.deadline, '%Y-%m-%d %H:%i') AS deadline_text,
                       DATE_FORMAT(t.deadline, '%Y-%m-%d') AS deadline_date_text,
                       (t.deadline IS NOT NULL AND t.deadline < NOW() AND t.handle_status <> 3) AS overdue
                FROM property_service_ticket t
                WHERE t.id = ? AND t.deleted = 0
                """, bizId);
        if (row == null) {
            throw notFound("服务工单");
        }
        String ticketNo = s(row, "ticket_no");
        Integer status = integer(row, "handle_status");

        Map<String, Object> ticket = new LinkedHashMap<>();
        ticket.put("ticketNo", ticketNo);
        ticket.put("sourceText", label(integer(row, "source"), SOURCE, "现场"));
        ticket.put("type", s(row, "type"));
        ticket.put("content", s(row, "content"));
        ticket.put("statusText", label(status, HANDLE_STATUS, "待受理"));
        ticket.put("done", status != null && status == 3);
        Object overdueFlag = row.get("overdue");
        boolean overdue = overdueFlag instanceof Number n ? n.intValue() == 1 : "1".equals(String.valueOf(overdueFlag));
        ticket.put("overdue", overdue);
        ticket.put("createTimeText", s(row, "create_time_text"));
        ticket.put("deadlineText", s(row, "deadline_text"));
        ticket.put("deadlineDateText", s(row, "deadline_date_text"));
        ticket.put("acceptor", ctx.getOperator());
        ticket.put("dept", "客户服务中心");
        ticket.put("remark", s(row, "remark"));

        PrintDoc doc = new PrintDoc();
        doc.setBizType(bizType());
        doc.setBizId(bizId);
        doc.setBizNo(ticketNo);
        doc.setTitle("服务工单处理单");
        doc.setQrContent(verifyUrl(bizType(), ticketNo));
        doc.setOrgName(settings.get(com.property_management.print.service.PrintSettingService.KEY_ORG_NAME, ""));
        doc.setOrgPhone(settings.get(com.property_management.print.service.PrintSettingService.KEY_ORG_PHONE, ""));
        doc.setOrgAddress(settings.get(com.property_management.print.service.PrintSettingService.KEY_ORG_ADDRESS, ""));
        doc.put("ticket", ticket);
        return doc;
    }
}
