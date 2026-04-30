package com.ruoyi.activiti.delegate;

import com.ruoyi.activiti.service.ISysNotificationService;
import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.JavaDelegate;
import org.activiti.engine.TaskService;
import org.activiti.engine.task.Task;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component("ccDelegate")
public class CcDelegate implements JavaDelegate {

    private static final Logger log = LoggerFactory.getLogger(CcDelegate.class);

    @Autowired
    private ISysNotificationService notificationService;

    @Autowired
    private TaskService taskService;

    @Override
    public void execute(DelegateExecution execution) {
        String processInstanceId = execution.getProcessInstanceId();
        String elementName = execution.getCurrentFlowElement() != null
                ? execution.getCurrentFlowElement().getName() : "抄送通知";

        // 获取抄送目标用户（从流程变量中获取）
        String nodeId = execution.getCurrentActivityId();
        Object ccUsersObj = execution.getVariable(nodeId + "Collection");
        if (ccUsersObj instanceof List) {
            @SuppressWarnings("unchecked")
            List<String> ccUsers = (List<String>) ccUsersObj;
            for (String userId : ccUsers) {
                try {
                    notificationService.sendNotification(
                            Long.parseLong(userId),
                            "流程抄送: " + elementName,
                            "您有一个流程抄送通知，请查看。",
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
}
