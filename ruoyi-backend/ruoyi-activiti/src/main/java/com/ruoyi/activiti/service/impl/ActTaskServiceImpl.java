package com.ruoyi.activiti.service.impl;

import com.github.pagehelper.Page;
import com.ruoyi.activiti.domain.ActFlowDesign;
import com.ruoyi.activiti.domain.ActWorkflowFormData;
import com.ruoyi.activiti.domain.WfNodeFieldPermission;
import com.ruoyi.activiti.domain.WfOperationLog;
import com.ruoyi.activiti.domain.dto.ActWorkflowFormDataDTO;
import com.ruoyi.activiti.domain.dto.ActTaskDTO;
import com.ruoyi.activiti.domain.dto.TaskApprovalDTO;
import com.ruoyi.activiti.domain.dto.TaskRejectDTO;
import com.ruoyi.activiti.domain.dto.TaskTransferDTO;
import com.ruoyi.activiti.mapper.ActFlowDesignMapper;
import com.ruoyi.activiti.mapper.WfNodeFieldPermissionMapper;
import com.ruoyi.activiti.mapper.WfOperationLogMapper;
import com.ruoyi.activiti.service.IActTaskService;
import com.ruoyi.activiti.service.IActWorkflowFormDataService;
import com.ruoyi.activiti.service.ISysNotificationService;
import com.ruoyi.common.core.page.PageDomain;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import org.activiti.bpmn.model.BpmnModel;
import org.activiti.bpmn.model.FlowElement;
import org.activiti.bpmn.model.FlowNode;
import org.activiti.bpmn.model.FormProperty;
import org.activiti.bpmn.model.Process;
import org.activiti.bpmn.model.SequenceFlow;
import org.activiti.bpmn.model.StartEvent;
import org.activiti.bpmn.model.UserTask;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.RuntimeService;
import org.activiti.engine.HistoryService;
import org.activiti.engine.ManagementService;
import org.activiti.engine.TaskService;
import org.activiti.engine.impl.identity.Authentication;
import org.activiti.engine.runtime.ProcessInstance;
import org.activiti.engine.history.HistoricActivityInstance;
import org.activiti.engine.impl.interceptor.Command;
import org.activiti.engine.impl.interceptor.CommandContext;
import org.activiti.engine.impl.persistence.entity.ExecutionEntity;
import org.activiti.engine.impl.persistence.entity.TaskEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ActTaskServiceImpl implements IActTaskService {

    private static final Logger log = LoggerFactory.getLogger(ActTaskServiceImpl.class);

    @Autowired
    private RepositoryService repositoryService;

    @Autowired
    private RuntimeService runtimeService;

    @Autowired
    private HistoryService historyService;

    @Autowired
    private ManagementService managementService;

    @Autowired
    private TaskService taskService;

    @Autowired
    private IActWorkflowFormDataService actWorkflowFormDataService;

    @Autowired
    private ActFlowDesignMapper actFlowDesignMapper;

    @Autowired
    private WfNodeFieldPermissionMapper fieldPermissionMapper;

    @Autowired
    private ISysNotificationService notificationService;

    @Autowired
    private WfOperationLogMapper wfOperationLogMapper;

    @Override
    public Page<ActTaskDTO> selectProcessDefinitionList(PageDomain pageDomain) {
        return getMyTodoTasks(pageDomain.getPageNum(), pageDomain.getPageSize());
    }

    @Override
    public Page<ActTaskDTO> getMyTodoTasks(Integer pageNum, Integer pageSize) {
        Long userIdLong = SecurityUtils.getLoginUser().getUser().getUserId();
        String userId = String.valueOf(userIdLong);
        List<org.activiti.engine.task.Task> allTasks = taskService.createTaskQuery()
                .list();
        log.info("Total tasks in engine: {}, querying for assignee: {}", allTasks.size(), userId);
        for (org.activiti.engine.task.Task t : allTasks) {
            log.info("Task: id={}, name={}, assignee={}", t.getId(), t.getName(), t.getAssignee());
        }

        List<org.activiti.engine.task.Task> tasks = allTasks.stream()
                .filter(t -> userId.equals(t.getAssignee()))
                .sorted((a, b) -> b.getCreateTime().compareTo(a.getCreateTime()))
                .skip((pageNum - 1) * pageSize)
                .limit(pageSize)
                .collect(Collectors.toList());
        long total = allTasks.stream().filter(t -> userId.equals(t.getAssignee())).count();

        Page<ActTaskDTO> page = new Page<>();
        page.setTotal((int) total);
        if (!tasks.isEmpty()) {
            Set<String> piIds = tasks.stream().map(org.activiti.engine.task.Task::getProcessInstanceId).collect(Collectors.toSet());
            List<ProcessInstance> pis = runtimeService.createProcessInstanceQuery()
                    .processInstanceIds(piIds).list();
            Map<String, ProcessInstance> piMap = pis.stream()
                    .collect(Collectors.toMap(ProcessInstance::getId, p -> p, (a, b) -> a));

            List<ActTaskDTO> dtos = tasks.stream().map(t -> {
                ProcessInstance pi = piMap.get(t.getProcessInstanceId());
                return new ActTaskDTO(t, pi);
            }).collect(Collectors.toList());
            page.addAll(dtos);
        }
        return page;
    }

    @Override
    public List<String> formDataShow(String taskID) {
        org.activiti.engine.task.Task task = taskService.createTaskQuery().taskId(taskID).singleResult();
        if (task == null) return null;

        // 通过流程定义key从设计表获取formJson
        ProcessInstance pi = runtimeService.createProcessInstanceQuery()
                .processInstanceId(task.getProcessInstanceId()).singleResult();
        if (pi == null) return null;

        String processKey = pi.getProcessDefinitionKey();
        List<ActFlowDesign> designList = actFlowDesignMapper.selectActFlowDesignByCode(processKey);
        ActFlowDesign design = (designList != null && !designList.isEmpty()) ? designList.get(0) : null;
        if (design == null || StringUtils.isEmpty(design.getFormJson())) return null;

        // 解析formJson返回控件ID列表
        try {
            com.alibaba.fastjson.JSONObject formJson = com.alibaba.fastjson.JSON.parseObject(design.getFormJson());
            com.alibaba.fastjson.JSONArray drawingList = formJson.getJSONArray("drawingList");
            if (drawingList == null) return null;
            List<String> fieldIds = new ArrayList<>();
            for (int i = 0; i < drawingList.size(); i++) {
                com.alibaba.fastjson.JSONObject item = drawingList.getJSONObject(i);
                String vModel = item.getString("vModel");
                if (StringUtils.isNotEmpty(vModel)) {
                    fieldIds.add(vModel);
                }
            }
            return fieldIds;
        } catch (Exception e) {
            log.warn("解析formJson失败: {}", e.getMessage());
            return null;
        }
    }

    @Override
    public int formDataSave(String taskID, List<ActWorkflowFormDataDTO> awfs) throws ParseException {
        org.activiti.engine.task.Task task = taskService.createTaskQuery().taskId(taskID).singleResult();
        if (task == null) throw new RuntimeException("任务不存在: " + taskID);

        ProcessInstance processInstance = runtimeService.createProcessInstanceQuery()
                .processInstanceId(task.getProcessInstanceId()).singleResult();

        List<ActWorkflowFormData> acwfds = new ArrayList<>();
        for (ActWorkflowFormDataDTO awf : awfs) {
            ActWorkflowFormData actWorkflowFormData = new ActWorkflowFormData(processInstance.getBusinessKey(), awf, task);
            acwfds.add(actWorkflowFormData);
        }

        if (task.getAssignee() == null) {
            taskService.claim(taskID, SecurityUtils.getUsername());
        }

        // 只保存表单数据，不完成任务
        if (acwfds.isEmpty()) {
            return 1;
        }
        return actWorkflowFormDataService.insertActWorkflowFormDatas(acwfds);
    }

    @Override
    public Map<String, Object> getStartFormData(String taskID) {
        org.activiti.engine.task.Task task = taskService.createTaskQuery().taskId(taskID).singleResult();
        if (task == null) throw new RuntimeException("任务不存在: " + taskID);

        ProcessInstance pi = runtimeService.createProcessInstanceQuery()
                .processInstanceId(task.getProcessInstanceId()).singleResult();

        String businessKey = pi.getBusinessKey();
        List<ActWorkflowFormData> formDataList = actWorkflowFormDataService
                .selectActWorkflowFormDataByBusinessKey(businessKey);

        String processKey = pi.getProcessDefinitionKey();
        List<ActFlowDesign> designList = actFlowDesignMapper.selectActFlowDesignByCode(processKey);
        ActFlowDesign design = (designList != null && !designList.isEmpty()) ? designList.get(0) : null;

        // P0-1: 优先使用流程变量中的快照formJson
        String formJson = design != null ? design.getFormJson() : null;
        try {
            Object sv = runtimeService.getVariable(pi.getId(), "_formJsonSnapshot");
            if (sv instanceof String) {
                formJson = (String) sv;
            }
        } catch (Exception e) {
            log.warn("读取快照变量失败，使用最新formJson: {}", e.getMessage());
        }

        // P0-2: 获取当前任务节点的字段权限
        Map<String, String> fieldPermissions = new HashMap<>();
        if (design != null) {
            try {
                List<WfNodeFieldPermission> perms = fieldPermissionMapper.selectByDesignIdAndNode(
                        design.getId(), task.getTaskDefinitionKey());
                for (WfNodeFieldPermission p : perms) {
                    String permStr;
                    switch (p.getPermission()) {
                        case 1: permStr = "editable"; break;
                        case 3: permStr = "hidden"; break;
                        default: permStr = "readonly"; break;
                    }
                    fieldPermissions.put(p.getFieldKey(), permStr);
                }
            } catch (Exception e) {
                log.warn("获取字段权限失败: {}", e.getMessage());
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("formJson", formJson);
        result.put("formData", formDataList);
        result.put("processName", pi.getName());
        result.put("businessKey", businessKey);
        result.put("fieldPermissions", fieldPermissions);
        return result;
    }

    @Override
    public int approveTask(String taskID, TaskApprovalDTO dto) throws ParseException {
        org.activiti.engine.task.Task task = taskService.createTaskQuery().taskId(taskID).singleResult();
        if (task == null) throw new RuntimeException("任务不存在: " + taskID);

        ProcessInstance processInstance = runtimeService.createProcessInstanceQuery()
                .processInstanceId(task.getProcessInstanceId()).singleResult();

        // 保存审批意见到Activiti流程历史
        if (StringUtils.isNotEmpty(dto.getComment())) {
            Authentication.setAuthenticatedUserId(SecurityUtils.getUsername());
            taskService.addComment(taskID, task.getProcessInstanceId(), dto.getComment());
        }

        // 处理表单数据
        List<ActWorkflowFormDataDTO> awfs = dto.getFormData();
        if (awfs == null) awfs = new ArrayList<>();

        Boolean hasVariables = false;
        HashMap<String, Object> variables = new HashMap<>();
        List<ActWorkflowFormData> acwfds = new ArrayList<>();
        for (ActWorkflowFormDataDTO awf : awfs) {
            ActWorkflowFormData actWorkflowFormData = new ActWorkflowFormData(processInstance.getBusinessKey(), awf, task);
            acwfds.add(actWorkflowFormData);
            if (!"f".equals(awf.getControlIsParam())) {
                variables.put(awf.getControlId(), awf.getControlValue());
                hasVariables = true;
            }
        }

        if (task.getAssignee() == null) {
            taskService.claim(taskID, SecurityUtils.getUsername());
        }

        // 驳回时设置流程变量
        if ("reject".equals(dto.getAction())) {
            variables.put("approved", false);
            hasVariables = true;
        }

        taskService.complete(taskID, hasVariables ? variables : null);

        // P1-2: 记录审批操作日志
        String action = "reject".equals(dto.getAction()) ? "REJECT" : "APPROVE";
        String detail = action + " " + task.getName() + (StringUtils.isNotEmpty(dto.getComment()) ? ": " + dto.getComment() : "");
        saveOperationLog(action, task.getProcessInstanceId(), taskID, processInstance.getBusinessKey(), null, detail);

        // 审批后通知下一个审批人
        try {
            List<org.activiti.engine.task.Task> nextTasks = taskService.createTaskQuery()
                    .processInstanceId(task.getProcessInstanceId()).list();
            for (org.activiti.engine.task.Task nextTask : nextTasks) {
                if (nextTask.getAssignee() != null) {
                    try {
                        Long nextUserId = Long.parseLong(nextTask.getAssignee());
                        notificationService.sendNotification(
                                nextUserId,
                                "新审批任务: " + nextTask.getName(),
                                "流程「" + (processInstance.getName() != null ? processInstance.getName() : "") + "」有待您审批的任务。",
                                "task_assign",
                                nextTask.getId()
                        );
                    } catch (NumberFormatException ignored) {}
                }
            }
        } catch (Exception e) {
            log.warn("发送审批通知失败: {}", e.getMessage());
        }

        if (acwfds.isEmpty()) {
            return 1;
        }
        return actWorkflowFormDataService.insertActWorkflowFormDatas(acwfds);
    }

    @Override
    public void rejectTask(String taskID, TaskRejectDTO dto) {
        org.activiti.engine.task.Task task = taskService.createTaskQuery().taskId(taskID).singleResult();
        if (task == null) throw new RuntimeException("任务不存在: " + taskID);

        String processInstanceId = task.getProcessInstanceId();
        String processDefinitionId = task.getProcessDefinitionId();
        String currentActivityId = task.getTaskDefinitionKey();

        // 查找目标节点
        String targetActivityId;
        if ("start".equals(dto.getTarget())) {
            targetActivityId = findFirstUserTask(processDefinitionId);
        } else {
            targetActivityId = findPreviousUserTask(processInstanceId, currentActivityId);
        }

        if (targetActivityId == null) {
            throw new RuntimeException("未找到可退回的目标节点");
        }

        // 记录退回意见
        Authentication.setAuthenticatedUserId(SecurityUtils.getUsername());
        String comment = StringUtils.isNotEmpty(dto.getComment()) ? dto.getComment() : "退回";
        taskService.addComment(taskID, processInstanceId, "退回: " + comment);

        // 获取目标节点的BPMN元素
        BpmnModel bpmnModel = repositoryService.getBpmnModel(processDefinitionId);
        FlowElement targetElement = bpmnModel.getMainProcess().getFlowElement(targetActivityId);

        // 通过内部Command API执行退回
        managementService.executeCommand((Command<Void>) commandContext -> {
            // 获取任务实体，标记canceled绕过运行中检查
            TaskEntity taskEntity = commandContext.getTaskEntityManager().findById(taskID);
            if (taskEntity != null) {
                taskEntity.setCanceled(true);
                commandContext.getTaskEntityManager().deleteTask(taskEntity, "退回", false, false);
            }

            // 获取流程实例根执行流
            ExecutionEntity rootExecution = commandContext.getExecutionEntityManager().findById(processInstanceId);
            if (rootExecution != null) {
                // 清理所有子执行流（多实例scope残留），避免跳过中间节点
                commandContext.getExecutionEntityManager().deleteChildExecutions(rootExecution, "退回清理");
                // 移动根执行流到目标节点
                rootExecution.setCurrentFlowElement(targetElement);
                commandContext.getAgenda().planContinueProcessOperation(rootExecution);
            }
            return null;
        });

        // P1-2: 记录退回操作日志
        saveOperationLog("REJECT", processInstanceId, taskID, null, null, "退回任务 " + task.getName() + "到" + ("start".equals(dto.getTarget()) ? "发起人" : "上一步") + ": " + comment);
    }

    private String findFirstUserTask(String processDefinitionId) {
        BpmnModel bpmnModel = repositoryService.getBpmnModel(processDefinitionId);
        Process process = bpmnModel.getMainProcess();
        for (FlowElement element : process.getFlowElements()) {
            if (element instanceof StartEvent) {
                StartEvent start = (StartEvent) element;
                for (SequenceFlow flow : start.getOutgoingFlows()) {
                    String targetId = findNextUserTask(process, flow.getTargetRef());
                    if (targetId != null) return targetId;
                }
            }
        }
        return null;
    }

    private String findNextUserTask(Process process, String elementId) {
        FlowElement element = process.getFlowElement(elementId);
        if (element instanceof UserTask) return element.getId();
        if (element instanceof SequenceFlow) {
            return findNextUserTask(process, ((SequenceFlow) element).getTargetRef());
        }
        if (element instanceof FlowNode) {
            for (SequenceFlow flow : ((FlowNode) element).getOutgoingFlows()) {
                String result = findNextUserTask(process, flow.getTargetRef());
                if (result != null) return result;
            }
        }
        return null;
    }

    private String findPreviousUserTask(String processInstanceId, String currentActivityId) {
        List<HistoricActivityInstance> activities = historyService.createHistoricActivityInstanceQuery()
                .processInstanceId(processInstanceId)
                .activityType("userTask")
                .finished()
                .orderByHistoricActivityInstanceEndTime()
                .desc()
                .list();

        for (HistoricActivityInstance activity : activities) {
            if (!currentActivityId.equals(activity.getActivityId())) {
                return activity.getActivityId();
            }
        }
        return null;
    }

    @Override
    public void transferTask(String taskID, TaskTransferDTO dto) {
        org.activiti.engine.task.Task task = taskService.createTaskQuery().taskId(taskID).singleResult();
        if (task == null) throw new RuntimeException("任务不存在: " + taskID);

        // 记录转办意见
        Authentication.setAuthenticatedUserId(SecurityUtils.getUsername());
        String comment = StringUtils.isNotEmpty(dto.getComment()) ? dto.getComment() : "转办";
        taskService.addComment(taskID, task.getProcessInstanceId(),
                "转办给用户" + dto.getTargetUserId() + ": " + comment);

        // 设置新审批人
        taskService.setAssignee(taskID, dto.getTargetUserId());

        // 通知新审批人
        try {
            Long targetUserId = Long.parseLong(dto.getTargetUserId());
            notificationService.sendNotification(
                    targetUserId,
                    "转办任务: " + task.getName(),
                    SecurityUtils.getUsername() + "将任务转办给您：" + comment,
                    "task_assign",
                    taskID
            );
        } catch (NumberFormatException ignored) {}

        // P1-2: 记录转办操作日志
        saveOperationLog("TRANSFER", task.getProcessInstanceId(), taskID, null, null, "转办任务 " + task.getName() + "给用户" + dto.getTargetUserId() + ": " + comment);
    }

    private void saveOperationLog(String operationType, String processInstanceId, String taskId, String businessKey, Long designId, String detail) {
        try {
            WfOperationLog logEntry = new WfOperationLog();
            logEntry.setOperationType(operationType);
            logEntry.setOperatorId(String.valueOf(SecurityUtils.getLoginUser().getUser().getUserId()));
            logEntry.setOperatorName(SecurityUtils.getUsername());
            logEntry.setProcessInstanceId(processInstanceId);
            logEntry.setTaskId(taskId);
            logEntry.setBusinessKey(businessKey);
            logEntry.setDesignId(designId);
            logEntry.setDetail(detail);
            logEntry.setCreatedTime(new java.util.Date());
            wfOperationLogMapper.insert(logEntry);
        } catch (Exception e) {
            log.warn("记录操作日志失败: {}", e.getMessage());
        }
    }
}
