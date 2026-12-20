-- 打印模板初始数据（由 print_seed_gen.py 从 print_templates/*.html|.css 生成，可重复执行：已存在则更新内容并版本 +1）
SET NAMES utf8mb4;
USE property_management;

-- 物业费缴费通知单（A5 横向两联）
INSERT INTO print_template (template_code, template_name, biz_type, paper_size, orientation, margin_mm, engine, html_content, css_content, copies, copy_labels, is_default, version, status, remark) VALUES ('FEE_BILL_A5', '物业费缴费通知单（A5 横向两联）', 'FEE_BILL', 'A5', 'landscape', '6,6,8,6', 'HTML', '<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head>
<meta charset="UTF-8"/>
<title th:text="${doc.title}">物业费缴费通知单</title>
</head>
<body>
<table class="copies"><tr>
  <td th:each="copy : ${doc.copies}" th:class="${''copy'' + (copy.index gt 1 ? '' copy-right'' : '''') + (copy.last and copy.index eq 1 ? '' copy-single'' : '''')}">
    <div class="org-line">
      <span class="org-name" th:text="${org.name}">XX 物业服务有限公司</span>
      <span class="copy-badge" th:text="${copy.label}">客户联</span>
    </div>
    <div class="doc-title" th:text="${doc.title}">物业费缴费通知单</div>
    <table class="meta"><tr>
      <td>单号：<b th:text="${bill.billNo}">ZD2026120768</b></td>
      <td class="tr">账期：<b th:text="${bill.billPeriod}">2026年12月</b></td>
    </tr></table>
    <table class="info">
      <tr>
        <td>小区：<span th:text="${house.projectName}">阳光新城</span></td>
        <td>房号：<span th:text="${house.fullName}">4栋 2单元 602</span></td>
      </tr>
      <tr>
        <td>业主：<span th:text="${owner.name}">陈*</span></td>
        <td>联系电话：<span th:text="${owner.phone}">135****1621</span></td>
      </tr>
    </table>
    <table class="detail">
      <thead>
        <tr><th>收费项目</th><th class="c">计费面积(㎡)</th><th class="c">收费标准</th><th class="num">应收金额(元)</th></tr>
      </thead>
      <tbody>
        <tr>
          <td th:text="${bill.itemName}">物业服务费</td>
          <td class="c" th:text="${house.areaText}">124.56</td>
          <td class="c" th:text="${bill.unitPriceText + '' 元/㎡·月''}">2.50 元/㎡·月</td>
          <td class="num" th:text="${bill.amountText}">311.40</td>
        </tr>
        <tr class="sum-row">
          <td colspan="3">合计应收（大写）：<b th:text="${''人民币 '' + bill.amountUpper}">人民币 叁佰壹拾壹元肆角整</b></td>
          <td class="num"><b th:text="${''¥ '' + bill.amountText}">¥ 311.40</b></td>
        </tr>
      </tbody>
    </table>
    <table class="pay-line"><tr>
      <td class="qr-cell"><img th:if="${doc.qr}" th:src="${doc.qr}" class="qr" alt="缴费二维码"/></td>
      <td class="pay-text">
        <div>缴费期限：<b th:text="${bill.payDeadline}">自出具之日起 15 日内</b></div>
        <div>缴费方式：微信 / 支付宝扫描左侧二维码，或至物业服务中心现场缴纳。</div>
        <div>温馨提示：请于期限内缴纳，逾期将按《物业服务合同》约定计收违约金。</div>
      </td>
    </tr></table>
    <div class="foot-line" th:text="${org.footer}">客服热线：400-880-1234　地址：杭州市西湖区文三路128号</div>
    <div class="foot-line muted">
      单据状态：<span th:text="${bill.statusText}">未缴费</span>　打印人：<span th:text="${doc.printedBy}">admin</span>　打印时间：<span th:text="${doc.printedAt}">2026-12-20 14:30</span>
    </div>
  </td>
</tr></table>
</body>
</html>
', '/* 物业费缴费通知单 · A5 横向两联（客户联 / 记账联） */
.copies { width: 100%; table-layout: fixed; border-collapse: collapse; }
.copy { width: 50%; vertical-align: top; padding: 0 2.6mm; }
.copy-single { width: 100%; padding: 0 2mm; }
.copy-right { border-left: 0.25mm dashed #94a3b8; padding-left: 3.4mm; }

.org-line { height: 6mm; border-bottom: 0.45mm solid #17365d; margin-bottom: 1.4mm; }
.org-name { font-size: 9pt; font-weight: bold; color: #17365d; letter-spacing: 0.3px; }
.copy-badge { float: right; font-size: 7pt; color: #17365d; border: 0.25mm solid #17365d; padding: 0.3mm 1.6mm; }
.doc-title { text-align: center; font-size: 14pt; font-weight: bold; letter-spacing: 2px; margin: 1.4mm 0 1.2mm; color: #111827; }
.meta { width: 100%; table-layout: fixed; font-size: 7.6pt; color: #475569; margin-bottom: 1.4mm; }
.meta td { padding: 0.3mm 0; }
.meta .tr { text-align: right; }
.info { width: 100%; table-layout: fixed; font-size: 8pt; border-top: 0.2mm solid #cbd5e1; border-bottom: 0.2mm solid #cbd5e1; margin-bottom: 1.6mm; }
.info td { padding: 0.8mm 1mm; line-height: 1.45; }
.info td:first-child { width: 52%; }
.info td + td { border-left: 0.2mm solid #e2e8f0; }

.detail { width: 100%; border: 0.3mm solid #94a3b8; font-size: 7.8pt; margin-bottom: 1.6mm; }
.detail th { background: #eef2f7; color: #334155; font-weight: bold; padding: 1mm 0.9mm; border: 0.25mm solid #94a3b8; text-align: left; line-height: 1.35; }
.detail td { padding: 1.1mm 0.9mm; border: 0.25mm solid #94a3b8; line-height: 1.4; vertical-align: middle; }
.detail .c { text-align: center; }
.detail .num { text-align: right; }
.detail .sum-row td { background: #f8fafc; }
.detail .sum-row b { color: #b91c1c; }

.pay-line { width: 100%; table-layout: fixed; margin-bottom: 1.2mm; }
.qr-cell { width: 18mm; vertical-align: top; padding-right: 2mm; }
.qr { width: 16mm; height: 16mm; }
.pay-text { font-size: 7.4pt; color: #475569; vertical-align: top; line-height: 1.55; }
.pay-text div { margin-bottom: 0.5mm; }
.pay-text b { color: #111827; }

.foot-line { font-size: 6.9pt; color: #64748b; line-height: 1.4; border-top: 0.2mm solid #cbd5e1; padding-top: 0.8mm; margin-top: 0.6mm; }
.muted { color: #64748b; border-top: none; padding-top: 0.3mm; margin-top: 0; }
', 2, '客户联,记账联', 1, 1, 1, '客户联+记账联左右两联，中间虚线裁切')
ON DUPLICATE KEY UPDATE template_name=VALUES(template_name), biz_type=VALUES(biz_type), paper_size=VALUES(paper_size), orientation=VALUES(orientation), margin_mm=VALUES(margin_mm), html_content=VALUES(html_content), css_content=VALUES(css_content), copies=VALUES(copies), copy_labels=VALUES(copy_labels), is_default=VALUES(is_default), status=1, remark=VALUES(remark), version=version+1;

-- 物业费收款收据（A5 横向两联）
INSERT INTO print_template (template_code, template_name, biz_type, paper_size, orientation, margin_mm, engine, html_content, css_content, copies, copy_labels, is_default, version, status, remark) VALUES ('PAYMENT_RECEIPT_A5', '物业费收款收据（A5 横向两联）', 'PAYMENT', 'A5', 'landscape', '6,6,7,6', 'HTML', '<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head>
<meta charset="UTF-8"/>
<title th:text="${doc.title}">物业费收款收据</title>
</head>
<body>
<table class="copies"><tr>
  <td th:each="copy : ${doc.copies}" th:class="${''copy'' + (copy.index gt 1 ? '' copy-right'' : '''') + (copy.last and copy.index eq 1 ? '' copy-single'' : '''')}">
    <div class="org-line">
      <span class="org-name" th:text="${org.name}">XX 物业服务有限公司</span>
      <span class="copy-badge" th:text="${copy.label}">客户联</span>
      <span th:if="${doc.reprint}" class="reprint-tag">补打</span>
    </div>
    <div class="doc-title" th:text="${doc.title}">物业费收款收据</div>
    <table class="meta"><tr>
      <td>收据号：<b th:text="${pay.serialNo}">SK202600001</b></td>
      <td class="tr">收款日期：<b th:text="${pay.payTimeText}">2026-01-01 08:48</b></td>
    </tr></table>

    <div class="amount-box">
      <div class="amount-upper">人民币（大写）：<b th:text="${pay.amountUpper}">贰佰玖拾柒元叁角肆分</b></div>
      <div class="amount-lower"><span class="yen">¥</span><span class="num" th:text="${pay.amountText}">297.34</span></div>
    </div>

    <table class="info">
      <tr>
        <td>交款人：<span th:text="${owner.name}">韩*</span></td>
        <td>收款方式：<b th:text="${pay.payMethodText}">微信</b></td>
      </tr>
      <tr>
        <td>小区：<span th:text="${house.projectName}">锦绣家园小区</span></td>
        <td>房号：<span th:text="${house.fullName}">1栋 1单元 101</span></td>
      </tr>
      <tr>
        <td colspan="2">对应账单：<span th:text="${bill.billNo}">ZD2026010287</span>　账期：<span th:text="${bill.billPeriod}">2026年01月</span>　费项：<span th:text="${bill.itemName}">物业服务费</span></td>
      </tr>
    </table>

    <table class="sign-line"><tr>
      <td class="sign-text">
        <div>收款人：<b th:text="${doc.printedBy}">admin</b>　收款单位（盖章）：</div>
        <div class="note">
          <span th:if="${doc.reprint}" class="reprint-tip">【补打】本收据为补打件，收据编号不变，与原收据具有同等效力。</span>
          <span th:unless="${doc.reprint}">本收据为缴费凭证，请妥善保管；退费、过户时须出示。</span>
        </div>
      </td>
      <td class="qr-cell"><img th:if="${doc.qr}" th:src="${doc.qr}" class="qr" alt="验真二维码"/></td>
    </tr></table>
    <div class="foot-line" th:text="${org.footer}">客服热线：400-880-1234　地址：杭州市西湖区文三路128号</div>
    <div class="foot-line muted">打印时间：<span th:text="${doc.printedAt}">2026-12-20 14:30</span>　动作：<span th:text="${doc.reprint ? ''补打 REPRINT'' : ''打印 PRINT''}">打印 PRINT</span></div>
  </td>
</tr></table>
</body>
</html>
', '/* 物业费收款收据 · A5 横向两联（客户联 / 记账联） */
.copies { width: 100%; table-layout: fixed; border-collapse: collapse; }
.copy { width: 50%; vertical-align: top; padding: 0 2.6mm; }
.copy-single { width: 100%; padding: 0 2mm; }
.copy-right { border-left: 0.25mm dashed #94a3b8; padding-left: 3.4mm; }

.org-line { height: 6mm; border-bottom: 0.45mm solid #17365d; margin-bottom: 1.4mm; }
.org-name { font-size: 9pt; font-weight: bold; color: #17365d; letter-spacing: 0.3px; }
.copy-badge { float: right; font-size: 7pt; color: #17365d; border: 0.25mm solid #17365d; padding: 0.3mm 1.6mm; }
.reprint-tag { float: right; margin-right: 1mm; font-size: 7pt; color: #b91c1c; font-weight: bold; }
.doc-title { text-align: center; font-size: 14pt; font-weight: bold; letter-spacing: 2px; margin: 1.4mm 0 1.2mm; color: #111827; }
.meta { width: 100%; table-layout: fixed; font-size: 7.5pt; color: #475569; margin-bottom: 1.5mm; }
.meta td { padding: 0.3mm 0; }
.meta .tr { text-align: right; }

.amount-box { border: 0.3mm solid #b91c1c; border-left: 1mm solid #b91c1c; background: #fff8f5; padding: 1.2mm 1.8mm; margin-bottom: 1.5mm; }
.amount-upper { font-size: 8pt; color: #7f1d1d; line-height: 1.45; }
.amount-upper b { font-size: 9pt; }
.amount-lower { text-align: right; color: #b91c1c; margin-top: 0.3mm; line-height: 1; }
.amount-lower .yen { font-size: 9pt; margin-right: 1mm; }
.amount-lower .num { font-size: 16pt; font-weight: bold; }

.info { width: 100%; table-layout: fixed; font-size: 7.8pt; border-top: 0.2mm solid #cbd5e1; border-bottom: 0.2mm solid #cbd5e1; margin-bottom: 1.5mm; }
.info td { padding: 0.65mm 0.8mm; line-height: 1.4; }
.info td:first-child { width: 50%; }
.info tr td + td { border-left: 0.2mm solid #e2e8f0; }
.info tr td[colspan] { border-left: none; }

.sign-line { width: 100%; table-layout: fixed; margin-bottom: 1mm; }
.sign-text { vertical-align: top; font-size: 7.8pt; line-height: 1.5; padding-top: 0.8mm; }
.sign-text .note { margin-top: 1.2mm; font-size: 7pt; color: #64748b; line-height: 1.45; }
.reprint-tip { color: #b91c1c; font-weight: bold; }
.qr-cell { width: 17mm; vertical-align: top; padding-left: 2mm; }
.qr { width: 15mm; height: 15mm; }

.foot-line { font-size: 6.9pt; color: #64748b; line-height: 1.4; border-top: 0.2mm solid #cbd5e1; padding-top: 0.8mm; margin-top: 0.6mm; }
.muted { color: #64748b; border-top: none; padding-top: 0.3mm; margin-top: 0; }
', 2, '客户联,记账联', 1, 1, 1, '补打自动叠加「补打」角标与水印')
ON DUPLICATE KEY UPDATE template_name=VALUES(template_name), biz_type=VALUES(biz_type), paper_size=VALUES(paper_size), orientation=VALUES(orientation), margin_mm=VALUES(margin_mm), html_content=VALUES(html_content), css_content=VALUES(css_content), copies=VALUES(copies), copy_labels=VALUES(copy_labels), is_default=VALUES(is_default), status=1, remark=VALUES(remark), version=version+1;

-- 报修派工单（A4 纵向两联）
INSERT INTO print_template (template_code, template_name, biz_type, paper_size, orientation, margin_mm, engine, html_content, css_content, copies, copy_labels, is_default, version, status, remark) VALUES ('REPAIR_DISPATCH_A4', '报修派工单（A4 纵向两联）', 'REPAIR', 'A4', 'portrait', '10,12,10,12', 'HTML', '<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head>
<meta charset="UTF-8"/>
<title th:text="${doc.title}">报修派工单</title>
</head>
<body>
<div th:each="copy : ${doc.copies}" th:class="${''stub'' + (copy.index gt 1 ? '' stub-second'' : '''')}">
  <div class="org-line">
    <span class="org-name" th:text="${org.name}">XX 物业服务有限公司</span>
    <span class="copy-badge" th:text="${copy.label}">存根联</span>
  </div>
  <div class="doc-title" th:text="${doc.title}">报修派工单</div>
  <table class="meta"><tr>
    <td>派工单号：<b th:text="${repair.repairNo}">BX20260001</b></td>
    <td>报修时间：<span th:text="${repair.createTimeText}">2026-11-01 16:50</span></td>
    <td class="tr">紧急程度：<span th:class="${repair.urgent ? ''urg urgtag'' : ''urg''}" th:text="${repair.urgencyText}">紧急</span></td>
  </tr></table>

  <table class="grid">
    <tr>
      <th>小区</th><td th:text="${house.projectName}">阳光新城</td>
      <th>房号</th><td th:text="${house.fullName}">4栋 2单元 602</td>
    </tr>
    <tr>
      <th>报修人</th><td th:text="${owner.name}">陈*</td>
      <th>联系电话</th><td th:text="${owner.phone}">135****1621</td>
    </tr>
    <tr>
      <th>报修类型</th><td th:text="${repair.repairType}">管道疏通</td>
      <th>处理状态</th><td th:text="${repair.statusText}">待受理</td>
    </tr>
    <tr>
      <th>期望上门</th><td th:text="${repair.expectTimeText}">2026-11-02 16:50</td>
      <th>承办部门</th><td th:text="${repair.dept}">工程维修部</td>
    </tr>
    <tr>
      <th>受理人</th><td th:text="${repair.acceptor}">admin</td>
      <th>备注</th><td th:text="${repair.remark}">-</td>
    </tr>
    <tr>
      <th>报修内容</th>
      <td colspan="3" class="desc" th:text="${repair.description}">主排污管堵塞返水</td>
    </tr>
  </table>

  <table class="record">
    <thead><tr><th class="w22">上门时间</th><th>处理情况记录</th><th class="w20">经办人签字</th></tr></thead>
    <tbody>
      <tr class="blank"><td></td><td></td><td></td></tr>
      <tr class="blank"><td></td><td></td><td></td></tr>
      <tr class="blank"><td></td><td></td><td></td></tr>
    </tbody>
  </table>

  <table class="sign"><tr>
    <td>业主签字确认：______________</td>
    <td>维修人员签字：______________</td>
    <td>完成时间：______________</td>
  </tr></table>
  <div class="note">服务承诺：接报后 30 分钟内响应，急修 2 小时内到场、24 小时内修复；维修完成后请对服务进行评价。</div>
  <div class="foot-line"><span th:text="${org.footer}">客服热线：400-880-1234</span>　打印人：<span th:text="${doc.printedBy}">admin</span>　<span th:text="${doc.printedAt}">2026-12-20 14:30</span></div>
</div>
</body>
</html>
', '/* 报修派工单 · A4 纵向两联（存根联 / 客户联） */
.stub { page-break-inside: avoid; break-inside: avoid; }
.stub-second { border-top: 0.3mm dashed #94a3b8; margin-top: 4mm; padding-top: 4mm; }

.org-line { height: 6mm; border-bottom: 0.45mm solid #17365d; margin-bottom: 1.2mm; }
.org-name { font-size: 10pt; font-weight: bold; color: #17365d; letter-spacing: 0.3px; }
.copy-badge { float: right; font-size: 7.5pt; color: #17365d; border: 0.25mm solid #17365d; padding: 0.3mm 2mm; }
.doc-title { text-align: center; font-size: 16pt; font-weight: bold; letter-spacing: 3px; margin: 1.2mm 0 1.4mm; color: #111827; }

.meta { width: 100%; table-layout: fixed; font-size: 8.2pt; color: #475569; padding-bottom: 1mm; margin-bottom: 1.6mm; }
.meta td { width: 34%; line-height: 1.4; }
.meta .tr { text-align: right; width: 32%; }
.urg { color: #1f2937; }
.urgtag { color: #b91c1c; font-weight: bold; }

.grid { width: 100%; table-layout: fixed; border: 0.3mm solid #94a3b8; font-size: 8.6pt; margin-bottom: 1.8mm; }
.grid th { width: 15%; background: #eef2f7; font-weight: bold; text-align: center; padding: 1.25mm 1.2mm; border: 0.25mm solid #94a3b8; color: #334155; }
.grid td { width: 35%; padding: 1.25mm 1.5mm; border: 0.25mm solid #94a3b8; line-height: 1.4; }
.grid td.desc { height: 12mm; vertical-align: top; line-height: 1.55; }

.record { width: 100%; table-layout: fixed; border: 0.3mm solid #94a3b8; font-size: 8.4pt; margin-bottom: 1.8mm; }
.record th { background: #eef2f7; color: #334155; text-align: left; padding: 1.1mm 1.5mm; border: 0.25mm solid #94a3b8; }
.record td { padding: 1.1mm 1.5mm; border: 0.25mm solid #94a3b8; }
.record .blank td { height: 7.5mm; }
.w22 { width: 22%; }
.w20 { width: 20%; }

.sign { width: 100%; table-layout: fixed; font-size: 8.4pt; margin-bottom: 1.2mm; }
.sign td { padding: 0.6mm 0; white-space: nowrap; }
.note { font-size: 7.4pt; color: #64748b; line-height: 1.45; }
.foot-line { font-size: 7pt; color: #64748b; line-height: 1.4; border-top: 0.2mm solid #cbd5e1; padding-top: 0.8mm; margin-top: 1mm; }
', 2, '存根联,客户联', 1, 1, 1, '上下两联：存根联 + 客户联，中间虚线裁切')
ON DUPLICATE KEY UPDATE template_name=VALUES(template_name), biz_type=VALUES(biz_type), paper_size=VALUES(paper_size), orientation=VALUES(orientation), margin_mm=VALUES(margin_mm), html_content=VALUES(html_content), css_content=VALUES(css_content), copies=VALUES(copies), copy_labels=VALUES(copy_labels), is_default=VALUES(is_default), status=1, remark=VALUES(remark), version=version+1;

-- 服务工单处理单（A4 纵向）
INSERT INTO print_template (template_code, template_name, biz_type, paper_size, orientation, margin_mm, engine, html_content, css_content, copies, copy_labels, is_default, version, status, remark) VALUES ('TICKET_HANDLE_A4', '服务工单处理单（A4 纵向）', 'TICKET', 'A4', 'portrait', '12,14,12,14', 'HTML', '<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head>
<meta charset="UTF-8"/>
<title th:text="${doc.title}">服务工单处理单</title>
</head>
<body>
<div class="sheet">
  <div class="org-line">
    <span class="org-name" th:text="${org.name}">XX 物业服务有限公司</span>
    <span class="status-badge" th:class="${ticket.done ? ''status-badge done'' : (ticket.overdue ? ''status-badge over'' : ''status-badge'')}" th:text="${ticket.statusText}">处理中</span>
  </div>
  <div class="doc-title" th:text="${doc.title}">服务工单处理单</div>
  <table class="meta"><tr>
    <td>工单号：<b th:text="${ticket.ticketNo}">GD20260001</b></td>
    <td>受理时间：<span th:text="${ticket.createTimeText}">2026-09-25 20:33</span></td>
    <td class="tr">处理时限：<span th:text="${ticket.deadlineText}">2026-09-27 00:00</span><span th:if="${ticket.overdue}" class="over-tip">（已超时）</span></td>
  </tr></table>

  <table class="grid">
    <tr>
      <th>工单来源</th><td th:text="${ticket.sourceText}">电话</td>
      <th>工单类型</th><td th:text="${ticket.type}">维修</td>
    </tr>
    <tr>
      <th>受理部门</th><td th:text="${ticket.dept}">客户服务中心</td>
      <th>受理人</th><td th:text="${ticket.acceptor}">admin</td>
    </tr>
    <tr>
      <th>工单内容</th>
      <td colspan="3" class="content-box" th:text="${ticket.content}">单元门禁无法刷卡</td>
    </tr>
    <tr>
      <th>备注</th>
      <td colspan="3" th:text="${ticket.remark}">-</td>
    </tr>
  </table>

  <div class="section-title">处理过程</div>
  <table class="records">
    <thead><tr><th class="w18">时间</th><th>处理内容</th><th class="w18">经办人</th><th class="w14">业主确认</th></tr></thead>
    <tbody>
      <tr class="blank"><td th:if="${ticket.done}" th:text="${ticket.overdue ? ''已超时'' : ''按期办结''}"></td><td th:if="${ticket.done}" th:text="${ticket.remark}"></td><td th:if="${ticket.done}" th:text="${ticket.acceptor}"></td><td th:if="${ticket.done}" th:text="${ticket.done ? ''已确认'' : ''''}"></td>
        <td th:unless="${ticket.done}"></td><td th:unless="${ticket.done}"></td><td th:unless="${ticket.done}"></td><td th:unless="${ticket.done}"></td></tr>
      <tr class="blank"><td></td><td></td><td></td><td></td></tr>
      <tr class="blank"><td></td><td></td><td></td><td></td></tr>
      <tr class="blank"><td></td><td></td><td></td><td></td></tr>
      <tr class="blank"><td></td><td></td><td></td><td></td></tr>
    </tbody>
  </table>

  <table class="grid review">
    <tr>
      <th>回访方式</th><td>□ 电话　□ 上门　□ 线上</td>
      <th>满意度评价</th><td>□ 非常满意　□ 满意　□ 一般　□ 不满意</td>
    </tr>
    <tr>
      <th>业主签字</th><td class="sign-cell"></td>
      <th>回访日期</th><td></td>
    </tr>
  </table>

  <div class="note">说明：本单一式两联（客户服务中心留存 / 回访归档），处理过程须如实填写；一般工单 24 小时内办结，紧急工单 2 小时内到场。</div>
  <div class="sign-row">
    <span>受理人（签字）：______________</span>
    <span>处理人（签字）：______________</span>
    <span>主管审核：______________</span>
  </div>
  <div class="foot-line">
    <span th:text="${org.footer}">客服热线：400-880-1234</span>
    <span class="right">打印人：<span th:text="${doc.printedBy}">admin</span>　<span th:text="${doc.printedAt}">2026-12-20 14:30</span></span>
  </div>
</div>
</body>
</html>
', '/* 服务工单处理单 · A4 纵向单页 */
.sheet { page-break-inside: avoid; break-inside: avoid; }
.org-line { height: 7mm; border-bottom: 0.5mm solid #17365d; margin-bottom: 2mm; }
.org-name { font-size: 10.5pt; font-weight: bold; color: #17365d; letter-spacing: 0.3px; }
.status-badge { float: right; font-size: 8pt; font-weight: bold; padding: 0.4mm 2.5mm; border: 0.25mm solid #2563eb; color: #2563eb; }
.status-badge.done { border-color: #059669; color: #059669; }
.status-badge.over { border-color: #b91c1c; color: #b91c1c; }
.doc-title { text-align: center; font-size: 18pt; font-weight: bold; letter-spacing: 3px; margin: 2mm 0 2mm; color: #111827; }
.meta { width: 100%; table-layout: fixed; font-size: 8.4pt; color: #475569; padding-bottom: 1.5mm; margin-bottom: 2.5mm; }
.meta td { width: 31%; line-height: 1.45; }
.meta .tr { text-align: right; width: 38%; }
.over-tip { color: #b91c1c; font-weight: bold; }

.grid { width: 100%; table-layout: fixed; border: 0.3mm solid #94a3b8; font-size: 9pt; margin-bottom: 3mm; }
.grid th { width: 15%; background: #eef2f7; font-weight: bold; text-align: center; padding: 1.7mm 1.5mm; border: 0.25mm solid #94a3b8; color: #334155; }
.grid td { width: 35%; padding: 1.7mm 2mm; border: 0.25mm solid #94a3b8; line-height: 1.45; }
.grid td.content-box { height: 28mm; vertical-align: top; line-height: 1.65; }

.section-title { font-size: 10pt; font-weight: bold; color: #17365d; margin: 1mm 0 1.4mm; padding-left: 2mm; border-left: 1mm solid #17365d; }
.records { width: 100%; table-layout: fixed; border: 0.3mm solid #94a3b8; font-size: 8.6pt; margin-bottom: 3mm; }
.records th { background: #eef2f7; color: #334155; text-align: left; padding: 1.3mm 1.8mm; border: 0.25mm solid #94a3b8; }
.records td { padding: 1.3mm 1.8mm; border: 0.25mm solid #94a3b8; vertical-align: top; line-height: 1.45; }
.records .blank td { height: 12mm; }
.records td.hand { color: #1f2937; }
.w18 { width: 18%; }
.w14 { width: 14%; }

.review { margin-top: 1mm; }
.review td { padding: 1.8mm 2mm; font-size: 8.6pt; }
.review .sign-cell { height: 13mm; }

.note { font-size: 8pt; color: #64748b; line-height: 1.6; margin: 0 0 3mm; }
.sign-row { width: 100%; font-size: 8.8pt; margin: 5mm 0 5mm; white-space: nowrap; }
.sign-row span { display: inline-block; width: 32%; }
.foot-line { font-size: 7.4pt; color: #64748b; line-height: 1.45; border-top: 0.2mm solid #cbd5e1; padding-top: 1.2mm; }
.foot-line .right { float: right; }
', 1, '', 1, 1, 1, '含处理过程记录与回访评价栏')
ON DUPLICATE KEY UPDATE template_name=VALUES(template_name), biz_type=VALUES(biz_type), paper_size=VALUES(paper_size), orientation=VALUES(orientation), margin_mm=VALUES(margin_mm), html_content=VALUES(html_content), css_content=VALUES(css_content), copies=VALUES(copies), copy_labels=VALUES(copy_labels), is_default=VALUES(is_default), status=1, remark=VALUES(remark), version=version+1;

-- 物业费欠费催缴通知单（A4 纵向）
INSERT INTO print_template (template_code, template_name, biz_type, paper_size, orientation, margin_mm, engine, html_content, css_content, copies, copy_labels, is_default, version, status, remark) VALUES ('ARREARS_NOTICE_A4', '物业费欠费催缴通知单（A4 纵向）', 'ARREARS', 'A4', 'portrait', '14,16,12,16', 'HTML', '<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head>
<meta charset="UTF-8"/>
<title th:text="${doc.title}">物业费欠费催缴通知单</title>
</head>
<body>
<div class="sheet">
  <div class="org-line">
    <span class="org-name" th:text="${org.name}">XX 物业服务有限公司</span>
    <span class="doc-no">编号：<span th:text="${doc.bizNo}">CJ1-101</span></span>
  </div>
  <div class="doc-title" th:text="${doc.title}">物业费欠费催缴通知单</div>

  <div class="to-line">致：<b th:text="${owner.name}">陈*</b> 先生/女士　（<span th:text="${house.projectName}">阳光新城</span> · <span th:text="${house.fullName}">4栋 2单元 602</span>）</div>

  <p class="para">您好！经我司核查，您名下上述房屋截至 <b th:text="${arrears.issueDateText}">2026年12月20日</b> 尚有物业费欠费未缴清，欠费明细如下：</p>

  <table class="detail">
    <thead>
      <tr><th class="w8">序号</th><th>账期</th><th>账单状态</th><th class="num">应收金额(元)</th><th class="num">已缴金额(元)</th><th class="num">欠缴金额(元)</th></tr>
    </thead>
    <tbody>
      <tr th:each="b, st : ${bills}">
        <td class="c" th:text="${st.count}">1</td>
        <td th:text="${b.period}">2026年01月</td>
        <td th:text="${b.statusText}">未缴费</td>
        <td class="num" th:text="${b.dueText}">325.08</td>
        <td class="num" th:text="${b.paidText}">0.00</td>
        <td class="num" th:text="${b.owedText}">325.08</td>
      </tr>
      <tr class="sum-row">
        <td colspan="5">欠缴合计（大写）：<b th:text="${''人民币 '' + arrears.amountUpper}">人民币 叁佰贰拾伍元零捌分</b></td>
        <td class="num"><b th:text="${''¥ '' + arrears.amountText}">¥ 325.08</b></td>
      </tr>
    </tbody>
  </table>

  <table class="payment">
    <tr>
      <td class="payment-copy">
        <p class="para">请您于 <b class="red" th:text="${arrears.deadlineText}">2026年12月27日</b> 前通过以下方式缴清上述款项：</p>
        <ol class="ways">
          <li>微信 / 支付宝扫描右侧二维码在线缴纳；</li>
          <li>至小区物业服务中心前台现场缴纳（工作时间 8:30 - 20:00）；</li>
          <li>联系客服热线 <b th:text="${org.phone}">400-880-1234</b> 预约上门收取。</li>
        </ol>
      </td>
      <td class="qr-panel">
        <img th:if="${doc.qr}" th:src="${doc.qr}" class="qr" alt="缴费二维码"/>
        <div class="qr-cap">扫码缴费 / 验真</div>
      </td>
    </tr>
  </table>

  <p class="para">逾期未缴的，我司将依据《物业服务合同》约定计收违约金，并保留通过法律途径追缴的权利。如您已完成缴纳，请忽略本通知并联系客服核实。</p>

  <table class="contact">
    <tr>
      <td>逾期天数：<b th:text="${arrears.overdueDays}">280</b> 天</td>
      <td>历史催缴：<b th:text="${arrears.dunCount}">1</b> 次</td>
      <td>催缴状态：<b th:text="${arrears.dunStatusText}">已催缴</b></td>
      <td>欠费账单：<b th:text="${arrears.billCount}">1</b> 笔</td>
    </tr>
  </table>

  <table class="sign"><tr>
    <td class="sign-stamp">催缴单位（盖章）：<br/><br/><b th:text="${org.name}">XX 物业服务有限公司</b></td>
    <td class="sign-date"><br/>催缴日期：<b th:text="${arrears.issueDateText}">2026年12月20日</b></td>
  </tr></table>

  <div class="foot-line">
    <span th:text="${org.footer}">客服热线：400-880-1234</span>
    <span class="right">打印人：<span th:text="${doc.printedBy}">admin</span>　<span th:text="${doc.printedAt}">2026-12-20 14:30</span></span>
  </div>
</div>
</body>
</html>
', '/* 物业费欠费催缴通知单 · A4 纵向，一户一页；账单较多时自动续页并重复表头 */
.sheet { width: 100%; }
.org-line { height: 7mm; border-bottom: 0.5mm solid #17365d; }
.org-name { font-size: 10.5pt; font-weight: bold; color: #17365d; letter-spacing: 0.3px; }
.doc-no { float: right; font-size: 8.4pt; color: #64748b; }
.doc-title { text-align: center; font-size: 19pt; font-weight: bold; letter-spacing: 3px; color: #17365d; margin: 5mm 0 4mm; }
.to-line { font-size: 10.5pt; line-height: 1.6; margin-bottom: 3mm; padding-bottom: 2.5mm; border-bottom: 0.25mm solid #cbd5e1; }
.para { font-size: 10pt; line-height: 1.8; margin: 2.5mm 0; text-align: justify; }
.para .red { color: #b91c1c; font-size: 11pt; }
.ways { font-size: 9.5pt; line-height: 1.75; margin: 1mm 0 0; padding-left: 6mm; }
.ways li { margin-bottom: 0.8mm; }

.detail { width: 100%; table-layout: fixed; border: 0.3mm solid #94a3b8; font-size: 8.8pt; margin: 3mm 0; }
.detail th { background: #eef2f7; color: #334155; font-weight: bold; padding: 1.6mm 1.3mm; border: 0.25mm solid #94a3b8; text-align: left; line-height: 1.4; }
.detail td { padding: 1.6mm 1.3mm; border: 0.25mm solid #94a3b8; line-height: 1.45; }
.detail .c { text-align: center; }
.detail .num { text-align: right; }
.detail .sum-row td { background: #f8fafc; }
.detail .sum-row b { color: #b91c1c; }
.w8 { width: 9%; }

.payment { width: 100%; table-layout: fixed; border: 0.25mm solid #cbd5e1; background: #f8fafc; margin: 3mm 0; page-break-inside: avoid; }
.payment-copy { padding: 0 3mm 0 1mm; vertical-align: top; }
.payment-copy .para { margin-top: 1mm; }
.qr-panel { width: 36mm; padding: 2mm 0; text-align: center; vertical-align: middle; border-left: 0.25mm solid #cbd5e1; background: #ffffff; }
.qr { width: 25mm; height: 25mm; }
.qr-cap { font-size: 7.5pt; color: #64748b; margin-top: 1mm; }

.contact { width: 100%; table-layout: fixed; clear: both; border: 0.25mm solid #cbd5e1; background: #f8fafc; font-size: 8.8pt; margin: 3mm 0; page-break-inside: avoid; }
.contact td { padding: 1.8mm 1.2mm; text-align: center; border-right: 0.25mm solid #e2e8f0; line-height: 1.45; }
.contact td:last-child { border-right: none; }
.contact b { color: #111827; }

.sign { width: 100%; table-layout: fixed; margin-top: 6mm; font-size: 10pt; page-break-inside: avoid; }
.sign td { width: 50%; vertical-align: top; }
.sign-stamp { line-height: 1.8; }
.sign-date { text-align: right; line-height: 1.8; }
.sign b { color: #111827; }

.foot-line { font-size: 7.5pt; color: #64748b; line-height: 1.45; border-top: 0.2mm solid #cbd5e1; padding-top: 1.2mm; margin-top: 7mm; }
.foot-line .right { float: right; }
', 1, '', 1, 1, 1, '一户一页，列明全部欠费账期与金额')
ON DUPLICATE KEY UPDATE template_name=VALUES(template_name), biz_type=VALUES(biz_type), paper_size=VALUES(paper_size), orientation=VALUES(orientation), margin_mm=VALUES(margin_mm), html_content=VALUES(html_content), css_content=VALUES(css_content), copies=VALUES(copies), copy_labels=VALUES(copy_labels), is_default=VALUES(is_default), status=1, remark=VALUES(remark), version=version+1;

-- 通知公告张贴版（A4 纵向）
INSERT INTO print_template (template_code, template_name, biz_type, paper_size, orientation, margin_mm, engine, html_content, css_content, copies, copy_labels, is_default, version, status, remark) VALUES ('NOTICE_POSTER_A4', '通知公告张贴版（A4 纵向）', 'NOTICE', 'A4', 'portrait', '12,14,12,14', 'HTML', '<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head>
<meta charset="UTF-8"/>
<title th:text="${notice.title}">通知公告</title>
</head>
<body>
<div class="poster">
  <div class="poster-top">
    <span class="org-name" th:text="${org.name}">XX 物业服务有限公司</span>
    <span class="poster-tag">张贴版</span>
  </div>
  <div class="rule"></div>
  <h1 class="poster-title" th:text="${notice.title}">关于缴纳2026年12月物业费的通知</h1>
  <div class="poster-meta">
    发布范围：<span th:text="${notice.scope}">全体业主</span>　｜　公告类型：<span th:text="${notice.type}">咨询</span>　｜　发布日期：<span th:text="${notice.publishDateText}">2026年12月18日</span>
  </div>
  <div class="poster-body" th:text="${notice.content}">各位业主：……</div>
  <div class="poster-sign">
    <div>特此公告。</div>
    <div class="sign-org" th:text="${org.name}">XX 物业服务有限公司</div>
    <div th:text="${notice.publishDateText}">2026年12月18日</div>
  </div>
  <table class="poster-foot"><tr>
    <td class="qr-cell"><img th:if="${doc.qr}" th:src="${doc.qr}" class="qr" alt="电子公告二维码"/></td>
    <td class="foot-text">
      <div th:text="${org.footer}">客服热线：400-880-1234　地址：杭州市西湖区文三路128号</div>
      <div class="muted">扫码查看电子公告 · 本张贴版由系统生成，打印人：<span th:text="${doc.printedBy}">admin</span>　<span th:text="${doc.printedAt}">2026-12-20 14:30</span></div>
    </td>
  </tr></table>
</div>
</body>
</html>
', '/* 通知公告张贴页 · A4 纵向 */
.poster { width: 100%; }
.poster-top { height: 8mm; }
.org-name { font-size: 10.5pt; font-weight: bold; color: #17365d; }
.poster-tag { float: right; font-size: 7.5pt; color: #17365d; border: 0.25mm solid #17365d; padding: 0.3mm 2mm; }
.rule { border-top: 0.6mm solid #17365d; margin-bottom: 1mm; }
.poster-title { text-align: center; font-size: 20pt; font-weight: bold; line-height: 1.45; letter-spacing: 1.5px; margin: 7mm 4mm 4mm; color: #111827; }
.poster-meta { text-align: center; font-size: 8.8pt; line-height: 1.6; color: #64748b; border-bottom: 0.25mm solid #cbd5e1; padding-bottom: 3mm; margin-bottom: 6mm; }
.poster-body { font-size: 12pt; line-height: 1.95; text-indent: 2em; min-height: 95mm; margin: 0 4mm; text-align: justify; color: #1f2937; white-space: pre-line; }
.poster-sign { margin: 7mm 6mm 0; text-align: right; font-size: 11pt; line-height: 1.9; page-break-inside: avoid; }
.poster-sign .sign-org { font-weight: bold; margin-top: 3mm; }
.poster-foot { width: 100%; table-layout: fixed; margin-top: 9mm; border-top: 0.25mm dashed #94a3b8; page-break-inside: avoid; }
.poster-foot td { padding-top: 2mm; vertical-align: middle; }
.qr-cell { width: 22mm; }
.qr { width: 17mm; height: 17mm; }
.foot-text { font-size: 8pt; color: #475569; line-height: 1.65; }
.muted { color: #64748b; font-size: 7.3pt; }
', 1, '', 1, 1, 1, '小区公告栏张贴版式')
ON DUPLICATE KEY UPDATE template_name=VALUES(template_name), biz_type=VALUES(biz_type), paper_size=VALUES(paper_size), orientation=VALUES(orientation), margin_mm=VALUES(margin_mm), html_content=VALUES(html_content), css_content=VALUES(css_content), copies=VALUES(copies), copy_labels=VALUES(copy_labels), is_default=VALUES(is_default), status=1, remark=VALUES(remark), version=version+1;
