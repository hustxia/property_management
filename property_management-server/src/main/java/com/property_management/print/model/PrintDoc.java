package com.property_management.print.model;

import lombok.Data;

import java.util.LinkedHashMap;
import java.util.Map;

/** 一张单据的数据装载结果：业务单号、标题、抬头单位、二维码内容、模板变量 */
@Data
public class PrintDoc {

    private String bizType;
    private Long bizId;
    /** 业务单号快照，写日志与文件名用 */
    private String bizNo;
    /** 单据标题（如「物业费缴费通知单」） */
    private String title;
    /** 二维码内容（验真 URL / 单号），空则不出二维码 */
    private String qrContent;
    /** 抬头单位（优先取项目关联物业公司；为空回落 print_setting.org.name） */
    private String orgName;
    private String orgPhone;
    private String orgAddress;
    /** 模板变量：bill/house/owner、pay、repair、ticket、arrears、notice… */
    private Map<String, Object> vars = new LinkedHashMap<>();
    /** 是否补打敏感类单据（目前仅收据：同一 bizId 已有成功打印记录即判为补打） */
    private boolean reprintAware;

    public PrintDoc put(String key, Object value) {
        vars.put(key, value);
        return this;
    }
}
