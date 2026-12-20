package com.property_management.common.flow;

import java.util.List;
import java.util.Map;

/**
 * V6.1 审批流统一契约：内置简易流（BuiltinFlowService）与 Activiti 引擎（ActivitiFlowService）
 * 二选一装配，controller.ftl 的四端点与本类的 todo/done/taskDetail 契约保持不变。
 */
public interface FlowService {

    void submit(String flowCode, Long bizId, String comment);

    void approve(String flowCode, Long bizId, String comment);

    void reject(String flowCode, Long bizId, String comment);

    List<FlowRecord> records(String flowCode, Long bizId);

    Map<String, Object> state(String flowCode, Long bizId);

    /** 我的待办：引擎各自实现（builtin=当前状态+角色匹配；activiti=TaskService 候选查询） */
    List<Map<String, Object>> todo();

    /** 我的已办 */
    List<Map<String, Object>> done();

    /** 任务详情：任务 + 业务单据 + 审批记录聚合 */
    Map<String, Object> taskDetail(String taskId);

    /** V9.17 会签投票：approvers 为空时用当前登录人；mode=ALL/ANY/VETO */
    default void countersign(String flowCode, Long bizId, List<Map<String, Object>> approvers,
                             String mode, String comment, boolean approved) {
        throw new UnsupportedOperationException("当前 FlowService 实现未支持会签");
    }

    /** V9.17 会签意见（投影成 approval_node 同构结构） */
    default List<Map<String, Object>> countersignOpinions(String flowCode, Long bizId, String nodeName) {
        throw new UnsupportedOperationException("当前 FlowService 实现未支持会签意见查询");
    }

    /** V9.17 委派（转办）：留 DELEGATE + DELEGATE_ASSIGN 流水 */
    default void delegate(String flowCode, Long bizId, Long toUserId, String toUserName, String reason) {
        throw new UnsupportedOperationException("当前 FlowService 实现未支持委派");
    }

    /** V9.17 设计器：流程定义 JSON 校验，返回 {valid, errors, normalized} */
    default Map<String, Object> validateDef(String defJson) {
        throw new UnsupportedOperationException("当前 FlowService 实现未支持流程定义校验");
    }

    /** V9.17 设计器：流程定义按 flowCode 幂等 upsert */
    default void saveDef(String defJson) {
        throw new UnsupportedOperationException("当前 FlowService 实现未支持流程定义保存");
    }
}
