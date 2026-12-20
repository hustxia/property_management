package com.property_management.print.provider;

import com.property_management.print.model.PrintContext;
import com.property_management.print.model.PrintDoc;

/**
 * 单据数据装载扩展点：每种业务单据一个实现（@Component），渲染服务按 template.bizType 路由。
 */
public interface PrintDataProvider {

    /** 业务类型：FEE_BILL / PAYMENT / REPAIR / TICKET / ARREARS / NOTICE */
    String bizType();

    /** 装载一张单据；记录不存在时抛 PrintException(404, 明确提示) */
    PrintDoc load(long bizId, PrintContext ctx);

    /** 模板在线预览用的样例数据 ID（最近一条业务记录）；无数据返回 null */
    default Long latestId() {
        return null;
    }
}
