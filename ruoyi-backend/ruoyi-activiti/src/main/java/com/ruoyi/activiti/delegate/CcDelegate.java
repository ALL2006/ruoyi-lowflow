package com.ruoyi.activiti.delegate;

import com.ruoyi.activiti.domain.ActCcRecord;
import com.ruoyi.activiti.service.IActCcRecordService;
import com.ruoyi.activiti.service.ISysNotificationService;
import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.JavaDelegate;
import org.activiti.engine.HistoryService;
import org.activiti.engine.RuntimeService;
import org.activiti.engine.history.HistoricProcessInstance;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component("ccDelegate")
public class CcDelegate implements JavaDelegate {

    private static final Logger log = LoggerFactory.getLogger(CcDelegate.class);

    @Autowired
    private IActCcRecordService ccRecordService;

    @Autowired
    private ISysNotificationService notificationService;

    @Autowired
    private RuntimeService runtimeService;

    @Autowired
    private HistoryService historyService;

    @Override
    public void execute(DelegateExecution execution) {
        String processInstanceId = execution.getProcessInstanceId();
        String nodeId = execution.getCurrentActivityId();
        String elementName = execution.getCurrentFlowElement() != null
                ? execution.getCurrentFlowElement().getName() : "抄送通知";

        // 获取流程名称
        String processName = getProcessName(processInstanceId);

        // 获取businessKey
        String businessKey = getBusinessKey(processInstanceId);

        // 获取抄送目标用户（从流程变量中获取）
        Object ccUsersObj = execution.getVariable(nodeId + "Collection");
        if (ccUsersObj instanceof List) {
            @SuppressWarnings("unchecked")
            List<String> ccUsers = (List<String>) ccUsersObj;
            for (String userId : ccUsers) {
                // 写入抄送记录
                try {
                    ActCcRecord record = new ActCcRecord();
                    record.setProcessInstanceId(processInstanceId);
                    record.setProcessName(processName);
                    record.setTaskId(null);
                    record.setTaskName(elementName);
                    record.setSenderId(execution.getVariable("INITIATOR") != null
                            ? String.valueOf(execution.getVariable("INITIATOR")) : null);
                    record.setReceiverId(userId);
                    record.setBusinessKey(businessKey);
                    ccRecordService.insertCcRecord(record);
                } catch (Exception e) {
                    log.warn("写入抄送记录失败, userId={}: {}", userId, e.getMessage());
                }

                // 同时发送站内通知（保持兼容）
                try {
                    notificationService.sendNotification(
                            Long.parseLong(userId),
                            "流程抄送: " + elementName,
                            "流程「" + (processName != null ? processName : "") + "」有抄送给您的信息。",
                            "cc",
                            processInstanceId
                    );
                } catch (NumberFormatException e) {
                    log.warn("抄送用户ID格式错误: {}", userId);
                }
            }
        }

        log.info("抄送通知已发送 - 流程实例: {}, 节点: {}", processInstanceId, elementName);
    }

    private String getProcessName(String processInstanceId) {
        try {
            Object name = runtimeService.getVariable(processInstanceId, "processName");
            if (name instanceof String) return (String) name;
        } catch (Exception ignored) {}
        try {
            HistoricProcessInstance hpi = historyService.createHistoricProcessInstanceQuery()
                    .processInstanceId(processInstanceId).singleResult();
            if (hpi != null) return hpi.getName();
        } catch (Exception ignored) {}
        return null;
    }

    private String getBusinessKey(String processInstanceId) {
        try {
            HistoricProcessInstance hpi = historyService.createHistoricProcessInstanceQuery()
                    .processInstanceId(processInstanceId).singleResult();
            if (hpi != null) return hpi.getBusinessKey();
        } catch (Exception ignored) {}
        return null;
    }
}
