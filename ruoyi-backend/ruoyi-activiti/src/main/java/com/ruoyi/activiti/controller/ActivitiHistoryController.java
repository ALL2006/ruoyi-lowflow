package com.ruoyi.activiti.controller;


import com.ruoyi.activiti.domain.dto.ActivitiHighLineDTO;
import com.ruoyi.activiti.domain.dto.ApprovalTimelineDTO;
import com.ruoyi.activiti.domain.dto.ApprovalTimelineDTO.TimelineNode;
import com.ruoyi.activiti.service.IActivitiHistoryService;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.service.ISysUserService;
import org.activiti.bpmn.model.Process;
import org.activiti.bpmn.model.*;
import org.activiti.engine.HistoryService;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.TaskService;
import org.activiti.engine.history.HistoricActivityInstance;
import org.activiti.engine.history.HistoricProcessInstance;
import org.activiti.engine.history.HistoricTaskInstance;
import org.activiti.engine.history.HistoricTaskInstanceQuery;
import org.activiti.engine.task.Comment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;


@RestController
@RequestMapping("/activitiHistory")
public class ActivitiHistoryController {

    private static final Logger log = LoggerFactory.getLogger(ActivitiHistoryController.class);

    @Autowired
    private IActivitiHistoryService activitiHistoryService;

    @Autowired
    private HistoryService historyService;

    @Autowired
    private TaskService taskService;

    @Autowired
    private ISysUserService sysUserService;

    //流程图高亮
    @GetMapping("/gethighLine")
    public AjaxResult gethighLine(@RequestParam("instanceId") String instanceId) {

        ActivitiHighLineDTO activitiHighLineDTO = activitiHistoryService.gethighLine(instanceId);
        return AjaxResult.success(activitiHighLineDTO);


    }

    @PreAuthorize("@ss.hasPermi('process:application:query')")
    @GetMapping("/timeline")
    public AjaxResult timeline(@RequestParam("instanceId") String instanceId) {
        HistoricProcessInstance hpi = historyService.createHistoricProcessInstanceQuery()
                .processInstanceId(instanceId)
                .singleResult();
        if (hpi == null) {
            return AjaxResult.error("流程实例不存在: " + instanceId);
        }

        ApprovalTimelineDTO dto = new ApprovalTimelineDTO();
        dto.setProcessInstanceId(instanceId);
        dto.setProcessName(hpi.getProcessDefinitionName());
        dto.setStartTime(hpi.getStartTime() != null ? DateUtils.parseDateToStr("yyyy-MM-dd HH:mm:ss", hpi.getStartTime()) : null);
        dto.setEndTime(hpi.getEndTime() != null ? DateUtils.parseDateToStr("yyyy-MM-dd HH:mm:ss", hpi.getEndTime()) : null);
        dto.setStatus(hpi.getEndTime() != null ? "completed" : "running");

        List<HistoricTaskInstance> tasks = historyService.createHistoricTaskInstanceQuery()
                .processInstanceId(instanceId)
                .orderByHistoricTaskInstanceStartTime().asc()
                .list();

        Map<String, String> userNameCache = new HashMap<>();
        List<TimelineNode> nodes = new ArrayList<>();

        for (HistoricTaskInstance task : tasks) {
            TimelineNode node = new TimelineNode();
            node.setNodeName(task.getName());
            node.setStartTime(task.getStartTime() != null ? DateUtils.parseDateToStr("yyyy-MM-dd HH:mm:ss", task.getStartTime()) : null);
            node.setEndTime(task.getEndTime() != null ? DateUtils.parseDateToStr("yyyy-MM-dd HH:mm:ss", task.getEndTime()) : null);
            node.setStatus(task.getEndTime() != null ? "completed" : "pending");

            if (StringUtils.isNotEmpty(task.getAssignee())) {
                String nickName = userNameCache.computeIfAbsent(task.getAssignee(), u -> {
                    try {
                        SysUser user = sysUserService.selectUserByUserName(u);
                        return user != null ? user.getNickName() : u;
                    } catch (Exception e) {
                        return u;
                    }
                });
                node.setAssigneeName(nickName);
            }

            if (task.getEndTime() != null) {
                List<Comment> comments = taskService.getTaskComments(task.getId(), "comment");
                if (comments != null && !comments.isEmpty()) {
                    String fullComment = comments.get(0).getFullMessage();
                    node.setComment(fullComment);
                    String lowerComment = fullComment != null ? fullComment.toLowerCase() : "";
                    if (lowerComment.startsWith("退回")) {
                        node.setAction("REJECT");
                    } else if (lowerComment.startsWith("转办")) {
                        node.setAction("TRANSFER");
                    } else {
                        node.setAction("APPROVE");
                    }
                } else {
                    node.setAction("APPROVE");
                }
            }

            nodes.add(node);
        }

        dto.setNodes(nodes);
        return AjaxResult.success(dto);
    }

}
