package com.property_management.print;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.jupiter.api.Test;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import org.thymeleaf.templateresolver.StringTemplateResolver;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

public class PrintSpikeTest {

    private static String qr(String text) throws Exception {
        QRCodeWriter w = new QRCodeWriter();
        Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.MARGIN, 1);
        BitMatrix m = w.encode(text, BarcodeFormat.QR_CODE, 160, 160, hints);
        BufferedImage img = new BufferedImage(m.getWidth(), m.getHeight(), BufferedImage.TYPE_INT_RGB);
        for (int x = 0; x < m.getWidth(); x++) {
            for (int y = 0; y < m.getHeight(); y++) {
                img.setRGB(x, y, m.get(x, y) ? 0x000000 : 0xFFFFFF);
            }
        }
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        ImageIO.write(img, "png", bos);
        return "data:image/png;base64," + Base64.getEncoder().encodeToString(bos.toByteArray());
    }

    @Test
    void spike() throws Exception {
        String html = """
                <!DOCTYPE html><html xmlns:th="http://www.thymeleaf.org"><head><meta charset="UTF-8"/>
                <style>
                @page { size: 210mm 148mm; margin: 6mm 6mm 8mm 6mm;
                  @bottom-center { content: "第 " counter(page) " 页 / 共 " counter(pages) " 页"; font-family: SimHei; font-size: 8pt; color: #666; } }
                body { font-family: SimHei; font-size: 9pt; margin: 0; color: #1f2937; }
                table { border-collapse: collapse; width: 100%; }
                .title { font-size: 15pt; font-weight: bold; text-align: center; letter-spacing: 2px; }
                .row td { padding: 2px 4px; }
                </style></head><body>
                <div class="title" th:text="${title}">物业费缴费通知单</div>
                <table class="row"><tr><td>小区：<span th:text="${project}">锦绣家园小区</span></td><td>房号：2单元 602</td><td>业主：陈*</td></tr></table>
                <table border="1"><thead><tr><th>收费项目</th><th>面积(㎡)</th><th>应收金额(元)</th></tr></thead>
                <tbody><tr><td>物业服务费</td><td>124.56</td><td>311.40</td></tr></tbody></table>
                <div>合计应收：<b>人民币叁佰壹拾壹元肆角整</b> 测试生僻字：㛃 龘 鑫 饕餮</div>
                <img th:src="${qr}" style="width:22mm;height:22mm"/>
                </body></html>
                """;
        TemplateEngine engine = new TemplateEngine();
        StringTemplateResolver resolver = new StringTemplateResolver();
        resolver.setTemplateMode("HTML");
        engine.setTemplateResolver(resolver);
        Context ctx = new Context();
        ctx.setVariable("title", "物业费缴费通知单");
        ctx.setVariable("project", "锦绣家园小区");
        ctx.setVariable("qr", qr("https://example.com/verify/ZD2026120768"));
        String rendered = engine.process(html, ctx);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PdfRendererBuilder builder = new PdfRendererBuilder();
        builder.useFastMode();
        try (InputStream is = getClass().getResourceAsStream("/fonts/simhei.ttf")) {
            System.out.println("font stream = " + is);
            builder.useFont(() -> getClass().getResourceAsStream("/fonts/simhei.ttf"), "SimHei");
            builder.withHtmlContent(rendered, null);
            builder.toStream(out);
            builder.run();
        }
        byte[] pdf = out.toByteArray();
        Files.write(Path.of("D:/workspace/print_spike.pdf"), pdf);

        // PDFBox 后处理：斜向水印
        try (PDDocument doc = PDDocument.load(pdf)) {
            PDType0Font font = PDType0Font.load(doc, getClass().getResourceAsStream("/fonts/simhei.ttf"));
            for (PDPage page : doc.getPages()) {
                float w = page.getMediaBox().getWidth(), h = page.getMediaBox().getHeight();
                try (PDPageContentStream cs = new PDPageContentStream(doc, page, PDPageContentStream.AppendMode.APPEND, true, true)) {
                    cs.setNonStrokingColor(Color.GRAY);
                    cs.setGraphicsStateParameters(new org.apache.pdfbox.pdmodel.graphics.state.PDExtendedGraphicsState() {{ setNonStrokingAlphaConstant(0.12f); }});
                    cs.beginText();
                    cs.setFont(font, 26);
                    cs.setTextMatrix(org.apache.pdfbox.util.Matrix.getRotateInstance(Math.toRadians(30), 80, 120));
                    cs.showText("admin 2026-12-20 14:30 127.0.0.1");
                    cs.endText();
                }
            }
            String text = new PDFTextStripper().getText(doc);
            System.out.println("TEXT>>>" + text.replace("\n", " | "));
            BufferedImage img = new PDFRenderer(doc).renderImageWithDPI(0, 110);
            ImageIO.write(img, "png", new File("D:/workspace/print_spike.png"));
            System.out.println("pages=" + doc.getNumberOfPages() + " size=" + pdf.length);
        }
    }
}
