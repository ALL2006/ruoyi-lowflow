package com.ruoyi.activiti.service.impl;

import com.github.pagehelper.Page;
import com.ruoyi.activiti.domain.ActFlowDesign;
import com.ruoyi.activiti.domain.ActWorkflowFormData;
import com.ruoyi.activiti.domain.dto.ActWorkflowFormDataDTO;
import com.ruoyi.activiti.domain.dto.ActTaskDTO;
import com.ruoyi.activiti.domain.dto.TaskApprovalDTO;
import com.ruoyi.activiti.mapper.ActFlowDesignMapper;
import com.ruoyi.activiti.service.IActTaskService;
import com.ruoyi.activiti.service.IActWorkflowFormDataService;
import com.ruoyi.common.core.page.PageDomain;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import org.activiti.bpmn.model.FormProperty;
import org.activiti.bpmn.model.UserTask;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.RuntimeService;
import org.activiti.engine.TaskService;
import org.activiti.engine.impl.identity.Authentication;
import org.activiti.engine.runtime.ProcessInstance;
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
    private TaskService taskService;

    @Autowired
    private IActWorkflowFormDataService actWorkflowFormDataService;

    @Autowired
    private ActFlowDesignMapper actFlowDesignMapper;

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

        UserTask userTask = (UserTask) repositoryService.getBpmnModel(task.getProcessDefinitionId())
                .getFlowElement(task.getFormKey());
        if (userTask == null) return null;

        return userTask.getFormProperties().stream().map(FormProperty::getId).collect(Collectors.toList());
    }

    @Override
    public int formDataSave(String taskID, List<ActWorkflowFormDataDTO> awfs) throws ParseException {
        org.activiti.engine.task.Task task = taskService.createTaskQuery().taskId(taskID).singleResult();
        if (task == null) throw new RuntimeException("任务不存在: " + taskID);

        ProcessInstance processInstance = runtimeService.createProcessInstanceQuery()
                .processInstanceId(task.getProcessInstanceId()).singleResult();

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

        taskService.complete(taskID, hasVariables ? variables : null);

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
        ActFlowDesign design = actFlowDesignMapper.selectActFlowDesignByCode(processKey);

        Map<String, Object> result = new HashMap<>();
        result.put("formJson", design != null ? design.getFormJson() : null);
        result.put("formData", formDataList);
        result.put("processName", pi.getName());
        result.put("businessKey", businessKey);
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

        if (acwfds.isEmpty()) {
            return 1;
        }
        return actWorkflowFormDataService.insertActWorkflowFormDatas(acwfds);
    }
}
