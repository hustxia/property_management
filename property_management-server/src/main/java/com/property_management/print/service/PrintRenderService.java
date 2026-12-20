package com.property_management.print.service;

import com.property_management.print.model.PrintContext;
import com.property_management.print.model.PrintDoc;
import com.property_management.print.model.PrintTemplate;
import com.property_management.print.model.RenderResult;
import com.property_management.print.provider.PrintDataProvider;
import com.property_management.print.support.PrintException;
import com.property_management.print.support.QrCodeUtil;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.apache.pdfbox.pdmodel.graphics.state.PDExtendedGraphicsState;
import org.apache.pdfbox.util.Matrix;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.StringTemplateResolver;

import jakarta.annotation.PostConstruct;
import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 打印渲染内核：模板（库表） + 业务数据（Provider） → Thymeleaf 渲染 HTML → OpenHTMLtoPDF 输出 PDF
 * → PDFBox 叠加斜向水印 / 补打角标。
 *
 * <p>字体随 jar 打包（classpath:/fonts/simhei.ttf），不依赖服务器系统字体；
 * 页面尺寸/页边距/页码由模板元数据注入到 @page，模板自身 CSS 只负责版式。
 */
@Service
public class PrintRenderService {

    private static final Logger log = LoggerFactory.getLogger(PrintRenderService.class);
    private static final String FONT_FAMILY = "SimHei";
    private static final String FONT_PATH = "fonts/simhei.ttf";
    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final DateTimeFormatter TS_SEC = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Autowired
    private PrintTemplateService templateService;
    @Autowired
    private PrintSettingService settingService;
    @Autowired
    private PrintLogService logService;

    private final Map<String, PrintDataProvider> providers = new HashMap<>();
    private TemplateEngine engine;

    @Autowired
    public void setProviders(List<PrintDataProvider> providerList) {
        for (PrintDataProvider p : providerList) {
            providers.put(p.bizType(), p);
        }
    }

    @PostConstruct
    void init() {
        StringTemplateResolver resolver = new StringTemplateResolver();
        resolver.setTemplateMode(TemplateMode.HTML);
        resolver.setCacheable(false);
        engine = new TemplateEngine();
        engine.setTemplateResolver(resolver);
    }

    public PrintDataProvider provider(String bizType) {
        PrintDataProvider p = providers.get(bizType);
        if (p == null) {
            throw PrintException.badRequest("暂不支持打印该业务类型：" + bizType);
        }
        return p;
    }

    /**
     * 渲染单张单据（不写日志，日志由调用方按场景记录 action）。
     * 补打判定：收据类（reprintAware）已有成功打印记录 → action=REPRINT，PDF 叠加红章「补打」。
     */
    public RenderResult render(String templateCode, long bizId, PrintContext ctx) {
        long start = System.currentTimeMillis();
        PrintTemplate template = templateService.getEnabledByCode(templateCode);
        PrintDataProvider provider = provider(template.getBizType());
        PrintDoc doc = provider.load(bizId, ctx);
        String action = "PRINT";
        if (doc.isReprintAware() && logService.hasPrinted(doc.getBizType(), bizId)) {
            action = "REPRINT";
        }
        RenderResult result = new RenderResult();
        result.setAction(action);
        result.setTitle(doc.getTitle());
        result.setBizType(doc.getBizType());
        result.setBizNo(doc.getBizNo());
        result.setTemplateCode(template.getTemplateCode());
        result.setTemplate(template);

        String html = buildHtml(template, doc, ctx, action);
        result.setHtml(html);
        byte[] pdf = htmlToPdf(html);
        boolean watermarkOn = settingService.isWatermarkEnabled();
        String watermarkText = ctx.getOperator() + "  " + ctx.getPrintedAt().format(TS) + "  "
                + (ctx.getClientIp() == null || ctx.getClientIp().isBlank() ? "127.0.0.1" : ctx.getClientIp());
        pdf = decorate(pdf, watermarkText, "REPRINT".equals(action), watermarkOn);
        result.setPdf(pdf);
        log.info("print render template={} bizType={} bizNo={} action={} cost={}ms size={}B",
                template.getTemplateCode(), doc.getBizType(), doc.getBizNo(), action,
                System.currentTimeMillis() - start, pdf.length);
        return result;
    }

    /** 模板预览：取该业务最近一条记录渲染（不写打印日志） */
    public RenderResult preview(PrintTemplate template, PrintContext ctx) {
        PrintDataProvider provider = provider(template.getBizType());
        Long sampleId = provider.latestId();
        if (sampleId == null || sampleId <= 0) {
            throw PrintException.badRequest("该业务暂无样例数据，无法预览");
        }
        // 预览不复用 render()：模板可能是停用态、且不应触发补打判定
        PrintDoc doc = provider.load(sampleId, ctx);
        RenderResult result = new RenderResult();
        result.setAction("PREVIEW");
        result.setTitle(doc.getTitle());
        result.setBizType(doc.getBizType());
        result.setBizNo(doc.getBizNo());
        result.setTemplateCode(template.getTemplateCode());
        result.setTemplate(template);
        String html = buildHtml(template, doc, ctx, "PRINT");
        result.setHtml(html);
        byte[] pdf = decorate(htmlToPdf(html), ctx.getOperator() + "  模板预览", false, settingService.isWatermarkEnabled());
        result.setPdf(pdf);
        return result;
    }

    // ------------------------------------------------------------------ HTML 组装

    private String buildHtml(PrintTemplate template, PrintDoc doc, PrintContext ctx, String action) {
        Map<String, Object> vars = new HashMap<>(doc.getVars());
        Map<String, String> st = settingService.all();

        Map<String, Object> org = new LinkedHashMap<>();
        String orgName = firstNonBlank(doc.getOrgName(), st.get(PrintSettingService.KEY_ORG_NAME), "XX 物业服务有限公司");
        String orgPhone = firstNonBlank(doc.getOrgPhone(), st.get(PrintSettingService.KEY_ORG_PHONE), "");
        String orgAddress = firstNonBlank(doc.getOrgAddress(), st.get(PrintSettingService.KEY_ORG_ADDRESS), "");
        org.put("name", orgName);
        org.put("phone", orgPhone);
        org.put("address", orgAddress);
        org.put("logo", st.getOrDefault(PrintSettingService.KEY_ORG_LOGO, ""));
        org.put("footerNote", st.getOrDefault(PrintSettingService.KEY_FOOTER_NOTE, ""));
        StringBuilder footer = new StringBuilder();
        if (!orgPhone.isBlank()) {
            footer.append("客服热线：").append(orgPhone);
        }
        if (!orgAddress.isBlank()) {
            if (footer.length() > 0) {
                footer.append("　");
            }
            footer.append("地址：").append(orgAddress);
        }
        org.put("footer", footer.toString());
        vars.put("org", org);

        String printedAt = ctx.getPrintedAt().format(TS);
        String printedAtSec = ctx.getPrintedAt().format(TS_SEC);
        boolean reprint = "REPRINT".equals(action);
        List<Map<String, Object>> copies = new ArrayList<>();
        String labels = template.getCopyLabels();
        if (labels != null && !labels.isBlank()) {
            String[] arr = labels.split("[,，]");
            for (int i = 0; i < arr.length; i++) {
                Map<String, Object> c = new LinkedHashMap<>();
                c.put("index", i + 1);
                c.put("label", arr[i].trim());
                c.put("last", i == arr.length - 1);
                copies.add(c);
            }
        }
        if (copies.isEmpty() || copies.size() == 1) {
            Map<String, Object> c = new LinkedHashMap<>();
            c.put("index", 1);
            c.put("label", copies.isEmpty() ? "" : String.valueOf(copies.get(0).get("label")));
            c.put("last", true);
            copies = new ArrayList<>(List.of(c));
        }

        Map<String, Object> d = new LinkedHashMap<>();
        d.put("title", doc.getTitle());
        d.put("bizNo", doc.getBizNo());
        d.put("bizType", doc.getBizType());
        d.put("printedAt", printedAt);
        d.put("printedAtSec", printedAtSec);
        d.put("printedBy", ctx.getOperator());
        d.put("action", action);
        d.put("reprint", reprint);
        d.put("copies", copies);
        d.put("qr", QrCodeUtil.dataUri(doc.getQrContent(), 200));
        vars.put("doc", d);

        Context ctxTh = new Context(Locale.SIMPLIFIED_CHINESE);
        ctxTh.setVariables(vars);
        try {
            String html = engine.process(template.getHtmlContent(), ctxTh);
            String styleTag = "<style type=\"text/css\">\n" + baseCss(template) + "\n"
                    + (template.getCssContent() == null ? "" : template.getCssContent()) + "\n</style>";
            int headEnd = html.toLowerCase(Locale.ROOT).indexOf("</head>");
            if (headEnd >= 0) {
                return html.substring(0, headEnd) + styleTag + html.substring(headEnd);
            }
            return "<!DOCTYPE html><html><head>" + styleTag + "</head><body>" + html + "</body></html>";
        } catch (Exception e) {
            log.warn("Thymeleaf 渲染失败 template={}: {}", template.getTemplateCode(), e.getMessage());
            throw PrintException.server("打印模板渲染失败：" + template.getTemplateCode());
        }
    }

    private String baseCss(PrintTemplate template) {
        StringBuilder css = new StringBuilder();
        css.append("@page { size: ").append(cssPageSize(template)).append("; margin: ").append(cssMargins(template)).append(";");
        css.append(" @bottom-center { content: \"第 \" counter(page) \" 页 / 共 \" counter(pages) \" 页\"; ")
                .append("font-family: ").append(FONT_FAMILY).append("; font-size: 7.5pt; color: #94a3b8; } ");
        css.append(" }\n");
        css.append("* { box-sizing: border-box; }\n");
        css.append("html, body { margin: 0; padding: 0; }\n");
        css.append("body, table, td, th, div, span, p, li, h1, h2, h3, h4, h5, h6, b, strong, small, label { font-family: \"")
                .append(FONT_FAMILY).append("\"; }\n");
        css.append("body { font-size: 9pt; color: #1f2937; line-height: 1.5; -fs-font-size-adjust: none; }\n");
        css.append("table { border-collapse: collapse; -fs-table-paginate: paginate; }\n");
        css.append("thead { display: table-header-group; }\n");
        css.append("tfoot { display: table-footer-group; }\n");
        css.append("tr, .org-line, .doc-title, .sign, .sign-row, .foot-line { page-break-inside: avoid; break-inside: avoid; }\n");
        css.append("h1, h2, h3, .doc-title, .section-title { page-break-after: avoid; break-after: avoid; }\n");
        css.append("p, li { orphans: 3; widows: 3; }\n");
        css.append("td, th, p, li, .poster-body { word-wrap: break-word; }\n");
        css.append(".num { white-space: nowrap; font-variant-numeric: tabular-nums; }\n");
        css.append(".foot-line { clear: both; }\n");
        css.append("img { border: 0; }\n");
        return css.toString();
    }

    private String cssPageSize(PrintTemplate t) {
        double w;
        double h;
        switch (t.getPaperSize() == null ? "A4" : t.getPaperSize()) {
            case "A4" -> { w = 210; h = 297; }
            case "A5" -> { w = 148; h = 210; }
            case "A6" -> { w = 105; h = 148; }
            case "80MM" -> { w = 80; h = 160; }
            case "58MM" -> { w = 58; h = 120; }
            default -> {
                w = t.getWidthMm() == null ? 210 : t.getWidthMm();
                h = t.getHeightMm() == null ? 297 : t.getHeightMm();
            }
        }
        if ("landscape".equalsIgnoreCase(t.getOrientation())) {
            double tmp = w;
            w = h;
            h = tmp;
        }
        return num(w) + "mm " + num(h) + "mm";
    }

    /** margin_mm 存「上,右,下,左」，CSS margin 为「上 右 下 左」 */
    private String cssMargins(PrintTemplate t) {
        String m = t.getMarginMm();
        if (m == null || m.isBlank()) {
            m = "10,10,12,10";
        }
        String[] p = m.split(",");
        if (p.length != 4) {
            return "10mm 10mm 12mm 10mm";
        }
        return num(parseDouble(p[0])) + "mm " + num(parseDouble(p[1])) + "mm " + num(parseDouble(p[2])) + "mm " + num(parseDouble(p[3])) + "mm";
    }

    private static double parseDouble(String s) {
        try {
            return Double.parseDouble(s.trim());
        } catch (Exception e) {
            return 10;
        }
    }

    private static String num(double v) {
        if (v == Math.rint(v)) {
            return String.valueOf((long) v);
        }
        return String.valueOf(v);
    }

    // ------------------------------------------------------------------ HTML → PDF

    private byte[] htmlToPdf(String html) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFastMode();
            builder.useFont(PrintRenderService::openFont, FONT_FAMILY, 400,
                    com.openhtmltopdf.outputdevice.helper.BaseRendererBuilder.FontStyle.NORMAL, true);
            builder.useFont(PrintRenderService::openFont, FONT_FAMILY, 700,
                    com.openhtmltopdf.outputdevice.helper.BaseRendererBuilder.FontStyle.NORMAL, true);
            builder.withHtmlContent(html, null);
            builder.toStream(out);
            builder.run();
            return out.toByteArray();
        } catch (Exception e) {
            log.error("OpenHTMLtoPDF 渲染失败", e);
            String msg = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
            throw PrintException.server("PDF 生成失败：" + msg);
        }
    }

    private static InputStream openFont() {
        try {
            return new BufferedInputStream(new ClassPathResource(FONT_PATH).getInputStream());
        } catch (Exception e) {
            throw new IllegalStateException("缺少打包字体：" + FONT_PATH, e);
        }
    }

    // ------------------------------------------------------------------ 水印 / 补打章

    private byte[] decorate(byte[] pdf, String watermarkText, boolean reprint, boolean watermarkOn) {
        if (!watermarkOn && !reprint) {
            return pdf;
        }
        try (PDDocument doc = PDDocument.load(pdf)) {
            PDType0Font font = PDType0Font.load(doc, openFont(), true);
            int pageIndex = 0;
            for (PDPage page : doc.getPages()) {
                PDRectangle box = page.getMediaBox();
                float w = box.getWidth();
                float h = box.getHeight();
                try (PDPageContentStream cs = new PDPageContentStream(doc, page, PDPageContentStream.AppendMode.APPEND, true, true)) {
                    if (watermarkOn) {
                        drawWatermark(cs, font, w, h, watermarkText);
                    }
                    if (reprint && pageIndex == 0) {
                        drawReprintStamp(cs, font, w, h);
                    }
                }
                pageIndex++;
            }
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            doc.save(out);
            return out.toByteArray();
        } catch (Exception e) {
            // 水印/角标失败不阻断出票：宁可无水印也要把单据打出来
            log.warn("PDF 后处理（水印/补打章）失败，返回未叠加版本: {}", e.getMessage());
            return pdf;
        }
    }

    private void drawWatermark(PDPageContentStream cs, PDType0Font font, float w, float h, String text) throws Exception {
        float fontSize = 17f;
        try {
            float textWidth = font.getStringWidth(text) / 1000f * fontSize;
            float available = (float) (w * 0.92 / Math.cos(Math.toRadians(28)));
            if (textWidth > available) {
                fontSize = Math.max(9f, fontSize * available / textWidth);
            }
            PDExtendedGraphicsState gs = new PDExtendedGraphicsState();
            gs.setNonStrokingAlphaConstant(0.11f);
            cs.saveGraphicsState();
            cs.setGraphicsStateParameters(gs);
            cs.setNonStrokingColor(100, 116, 139);
            float[] ys = h > 600 ? new float[]{h * 0.30f, h * 0.72f} : new float[]{h * 0.34f};
            for (float y : ys) {
                cs.beginText();
                cs.setFont(font, fontSize);
                cs.setTextMatrix(Matrix.getRotateInstance(Math.toRadians(28), w * 0.05f, y));
                cs.showText(text);
                cs.endText();
            }
            cs.restoreGraphicsState();
        } catch (Exception e) {
            log.debug("水印文字绘制失败（可能含字体不支持的字符）: {}", e.getMessage());
        }
    }

    private void drawReprintStamp(PDPageContentStream cs, PDType0Font font, float w, float h) throws Exception {
        String text = "补 打";
        float bw = 66f;
        float bh = 28f;
        float x = w - bw - 16f;
        float y = h - bh - 12f;
        cs.saveGraphicsState();
        cs.setStrokingColor(220, 38, 38);
        cs.setNonStrokingColor(220, 38, 38);
        cs.setLineWidth(1.6f);
        cs.addRect(x, y, bw, bh);
        cs.stroke();
        float fs = 15f;
        float tw = font.getStringWidth(text) / 1000f * fs;
        cs.beginText();
        cs.setFont(font, fs);
        cs.newLineAtOffset(x + (bw - tw) / 2f, y + 8.5f);
        cs.showText(text);
        cs.endText();
        cs.restoreGraphicsState();
    }

    private static String firstNonBlank(String... values) {
        for (String v : values) {
            if (v != null && !v.isBlank()) {
                return v.trim();
            }
        }
        return "";
    }
}
