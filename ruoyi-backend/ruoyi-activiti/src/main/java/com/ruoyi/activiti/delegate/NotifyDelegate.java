package com.ruoyi.activiti.delegate;

import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.JavaDelegate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component("notifyDelegate")
public class NotifyDelegate implements JavaDelegate {

    private static final Logger log = LoggerFactory.getLogger(NotifyDelegate.class);

    @Override
    public void execute(DelegateExecution execution) {
        String processInstanceId = execution.getProcessInstanceId();
        String elementName = execution.getCurrentFlowElement() != null ? execution.getCurrentFlowElement().getName() : "unknown";
        log.info("通知节点 - 流程实例: {}, 节点: {}", processInstanceId, elementName);
        // TODO: 对接站内信/邮件/短信
    }
}
