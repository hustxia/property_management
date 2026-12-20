package com.property_management.print.provider;

import com.property_management.print.model.PrintContext;
import com.property_management.print.model.PrintDoc;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * P-07 通知公告张贴页：property_notice → A4 纵向张贴版。
 */
@Component
public class NoticePrintProvider extends AbstractPrintProvider {

    private static final DateTimeFormatter CN_DATE = DateTimeFormatter.ofPattern("yyyy年MM月dd日");

    @Override
    public String bizType() {
        return "NOTICE";
    }

    @Override
    public Long latestId() {
        return jdbc.queryForObject("SELECT COALESCE(MAX(id), 0) FROM property_notice WHERE deleted = 0", Long.class);
    }

    @Override
    public PrintDoc load(long bizId, PrintContext ctx) {
        Map<String, Object> row = one("""
                SELECT n.id, n.title, n.type, n.scope, n.content, n.remark,
                       DATE_FORMAT(n.publish_time, '%Y-%m-%d') AS publish_date_text,
                       DATE_FORMAT(n.publish_time, '%Y年%m月%d日') AS publish_cn_text,
                       DATE_FORMAT(n.publish_time, '%Y-%m-%d %H:%i') AS publish_time_text
                FROM property_notice n
                WHERE n.id = ? AND n.deleted = 0
                """, bizId);
        if (row == null) {
            throw notFound("通知公告");
        }
        String title = s(row, "title");
        Map<String, Object> notice = new LinkedHashMap<>();
        notice.put("title", title);
        notice.put("type", s(row, "type"));
        notice.put("scope", s(row, "scope").isEmpty() ? "全体业主" : s(row, "scope"));
        notice.put("content", s(row, "content"));
        notice.put("publishDateText", s(row, "publish_cn_text"));
        notice.put("publishTimeText", s(row, "publish_time_text"));
        notice.put("remark", s(row, "remark"));

        PrintDoc doc = new PrintDoc();
        doc.setBizType(bizType());
        doc.setBizId(bizId);
        doc.setBizNo("GG-" + bizId);
        doc.setTitle("通知公告");
        doc.setQrContent(verifyUrl(bizType(), String.valueOf(bizId)));
        doc.setOrgName(settings.get(com.property_management.print.service.PrintSettingService.KEY_ORG_NAME, ""));
        doc.setOrgPhone(settings.get(com.property_management.print.service.PrintSettingService.KEY_ORG_PHONE, ""));
        doc.setOrgAddress(settings.get(com.property_management.print.service.PrintSettingService.KEY_ORG_ADDRESS, ""));
        doc.put("notice", notice);
        doc.put("issueDateText", ctx.getPrintedAt().format(CN_DATE));
        return doc;
    }
}
