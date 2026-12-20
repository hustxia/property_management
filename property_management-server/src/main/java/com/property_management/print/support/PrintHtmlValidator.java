package com.property_management.print.support;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Attribute;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.Node;

import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * 模板 HTML 安全校验（保存/更新/预览前调用）。
 *
 * <p>不是「净化后存」而是「不合规直接拒绝」：模板是管理员维护的可信资产，
 * 被改写通常意味着误操作或越权，明确报错比静默裁剪更可控。规则：
 * <ul>
 *   <li>标签白名单：仅排版类标签，禁用 script/iframe/object/embed/form/link/base 等；</li>
 *   <li>属性白名单 + th:* 指令白名单：禁用 th:utext / th:insert / th:replace / th:include / th:with；</li>
 *   <li>禁止 OGNL/SpEL 预处理样式 __${...}__ 与内联事件 on*、javascript: 协议；</li>
 *   <li>img/@src 仅允许 data:image/(png|jpeg|gif|webp);base64 或本站 /img/ 路径；</li>
 *   <li>模板体积 ≤ 256KB。</li>
 * </ul>
 */
public final class PrintHtmlValidator {

    public static final int MAX_HTML_BYTES = 256 * 1024;

    private static final Set<String> ALLOWED_TAGS = Set.of(
            "html", "head", "meta", "title", "style", "body",
            "table", "caption", "colgroup", "col", "thead", "tbody", "tfoot", "tr", "th", "td",
            "div", "span", "p", "b", "strong", "i", "em", "u", "s", "small", "br", "hr", "img",
            "h1", "h2", "h3", "h4", "h5", "h6", "ul", "ol", "li",
            "section", "header", "footer", "article", "aside", "label", "sub", "sup", "pre", "code", "blockquote"
    );

    private static final Set<String> ALLOWED_ATTRS = Set.of(
            "class", "id", "style", "width", "height", "colspan", "rowspan", "border",
            "cellpadding", "cellspacing", "align", "valign", "src", "alt", "title", "lang", "charset", "name", "content"
    );

    /** 允许的 th:* 指令（赋值方向：th:text 为服务端输出并转义，是安全的展示指令） */
    private static final Set<String> ALLOWED_TH = Set.of(
            "text", "each", "if", "unless", "src", "style", "class", "colspan", "rowspan", "width", "height", "align", "id", "title", "alt"
    );

    private static final Pattern DATA_IMG = Pattern.compile("^data:image/(png|jpeg|gif|webp);base64,[A-Za-z0-9+/=\\r\\n]+$");
    private static final Pattern LOCAL_IMG = Pattern.compile("^/img/[A-Za-z0-9_\\-./]+$");
    private static final Pattern PREPROCESS = Pattern.compile("__\\$\\{");
    private static final Pattern UNSAFE_URL = Pattern.compile("(?i)javascript:|vbscript:|data:text/html");

    private PrintHtmlValidator() {
    }

    public static void validate(String html) {
        if (html == null || html.isBlank()) {
            throw PrintException.badRequest("模板内容不能为空");
        }
        if (html.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > MAX_HTML_BYTES) {
            throw PrintException.badRequest("模板内容超过 256KB 上限，请拆分模板或精简样式");
        }
        if (PREPROCESS.matcher(html).find()) {
            throw PrintException.badRequest("模板内容禁止使用 __${...}__ 预处理表达式");
        }
        Document doc = Jsoup.parse(html);
        for (Element el : doc.getAllElements()) {
            String tag = el.tagName().toLowerCase(Locale.ROOT);
            if (tag.equals("#root")) {
                continue;
            }
            if (!ALLOWED_TAGS.contains(tag)) {
                throw PrintException.badRequest("模板包含不允许的标签：<" + tag + ">");
            }
            for (Attribute attr : el.attributes()) {
                String name = attr.getKey().toLowerCase(Locale.ROOT);
                String value = attr.getValue() == null ? "" : attr.getValue();
                if (name.startsWith("on")) {
                    throw PrintException.badRequest("模板禁止内联事件属性：" + name);
                }
                if (name.equals("xmlns:th") || name.equals("xmlns")) {
                    continue;
                }
                if (name.startsWith("th:")) {
                    String directive = name.substring(3);
                    if (!ALLOWED_TH.contains(directive)) {
                        throw PrintException.badRequest("模板禁止使用指令：" + name);
                    }
                } else if (!ALLOWED_ATTRS.contains(name)) {
                    throw PrintException.badRequest("模板包含不允许的属性：" + name + "（<" + tag + ">）");
                }
                if (UNSAFE_URL.matcher(value).find()) {
                    throw PrintException.badRequest("模板属性 " + name + " 含不安全的链接协议");
                }
                boolean isThSrc = name.equals("th:src") || name.equals("src");
                if (isThSrc && !value.isBlank()) {
                    checkImageSrc(value.trim());
                }
            }
            if (tag.equals("style")) {
                String css = el.data();
                if (css.contains("<")) {
                    throw PrintException.badRequest("样式内容禁止包含 HTML 标签字符");
                }
            }
        }
        // 文本里的内联样式内容检查（防 url(javascript:) 之类）
        Element body = doc.body();
        if (body != null && body.html().toLowerCase(Locale.ROOT).contains("javascript:")) {
            throw PrintException.badRequest("模板包含不安全的脚本链接");
        }
    }

    private static void checkImageSrc(String value) {
        // th:src 允许变量表达式（运行时由服务端数据装载给出 data URI），字面量必须是 data:image 或本站 /img/
        if (value.contains("${") && !value.contains("__")) {
            return;
        }
        if (DATA_IMG.matcher(value).matches() || LOCAL_IMG.matcher(value).matches()) {
            return;
        }
        throw PrintException.badRequest("图片地址仅允许 data:image/* 内联图或本站 /img/ 路径");
    }
}
