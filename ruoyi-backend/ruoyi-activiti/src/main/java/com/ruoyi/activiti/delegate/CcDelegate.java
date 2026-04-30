package com.ruoyi.activiti.delegate;

import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.JavaDelegate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component("ccDelegate")
public class CcDelegate implements JavaDelegate {

    private static final Logger log = LoggerFactory.getLogger(CcDelegate.class);

    @Override
    public void execute(DelegateExecution execution) {
        String processInstanceId = execution.getProcessInstanceId();
        String elementName = execution.getCurrentFlowElement() != null ? execution.getCurrentFlowElement().getName() : "unknown";
        log.info("抄送通知 - 流程实例: {}, 节点: {}", processInstanceId, elementName);
        // TODO: 实际抄送逻辑（站内信/邮件/短信通知）
    }
}
