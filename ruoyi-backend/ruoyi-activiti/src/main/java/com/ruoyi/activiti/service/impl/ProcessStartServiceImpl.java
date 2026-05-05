package com.ruoyi.activiti.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.ruoyi.activiti.domain.ActCcRecord;
import com.ruoyi.activiti.domain.ActFlowDesign;
import com.ruoyi.activiti.domain.ActWorkflowFormData;
import com.ruoyi.activiti.domain.WfFormVersion;
import com.ruoyi.activiti.domain.WfFormData;
import com.ruoyi.activiti.domain.WfOperationLog;
import com.ruoyi.activiti.domain.dto.StartProcessDTO;
import com.ruoyi.activiti.domain.vo.AllProcessInstanceVO;
import com.ruoyi.activiti.domain.vo.DeployedProcessVO;
import com.ruoyi.activiti.domain.vo.MyApplicationVO;
import com.ruoyi.activiti.mapper.ActFlowDesignMapper;
import com.ruoyi.activiti.mapper.WfFormVersionMapper;
import com.ruoyi.activiti.mapper.WfFormDataMapper;
import com.ruoyi.activiti.mapper.WfOperationLogMapper;
import com.ruoyi.activiti.service.IActCcRecordService;
import com.ruoyi.activiti.service.IActWorkflowFormDataService;
import com.ruoyi.activiti.service.IProcessStartService;
import com.ruoyi.activiti.service.ISysNotificationService;
import com.ruoyi.activiti.util.TitleExpressionUtil;
import com.ruoyi.common.core.domain.entity.SysDept;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.service.ISysUserService;
import org.activiti.engine.impl.identity.Authentication;
import org.activiti.engine.HistoryService;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.RuntimeService;
import org.activiti.engine.TaskService;
import org.activiti.engine.runtime.ProcessInstance;
import org.activiti.engine.history.HistoricProcessInstance;
import org.activiti.engine.repository.ProcessDefinition;
import org.activiti.engine.task.Task;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ProcessStartServiceImpl implements IProcessStartService {

    private static final Logger log = LoggerFactory.getLogger(ProcessStartServiceImpl.class);

    @Autowired
    private ActFlowDesignMapper actFlowDesignMapper;

    @Autowired
    private WfFormVersionMapper wfFormVersionMapper;

    @Autowired
    private RepositoryService repositoryService;

    @Autowired
    private RuntimeService runtimeService;

    @Autowired
    private HistoryService historyService;

    @Autowired
    private TaskService taskService;

    @Autowired
    private IActWorkflowFormDataService actWorkflowFormDataService;

    @Autowired
    private ISysNotificationService notificationService;

    @Autowired
    private IActCcRecordService ccRecordService;

    @Autowired
    private WfFormDataMapper wfFormDataMapper;

    @Autowired
    private WfOperationLogMapper wfOperationLogMapper;

    @Autowired
    private ISysUserService sysUserService;

    @Override
    public List<DeployedProcessVO> listDeployableProcesses() {
        ActFlowDesign query = new ActFlowDesign();
        query.setEnable(1);
        query.setIsTemplate(0);
        List<ActFlowDesign> designs = actFlowDesignMapper.selectActFlowDesignList(query);

        List<DeployedProcessVO> result = new ArrayList<>();
        for (ActFlowDesign design : designs) {
            if (StringUtils.isEmpty(design.getFormJson()) || StringUtils.isEmpty(design.getProcessJson())) {
                continue;
            }
            ProcessDefinition pd = repositoryService.createProcessDefinitionQuery()
                    .processDefinitionKey(design.getCode())
                    .latestVersion()
                    .singleResult();
            if (pd == null) {
                continue;
            }
            DeployedProcessVO vo = new DeployedProcessVO();
            vo.setDesignId(design.getId());
            vo.setProcessDefinitionKey(design.getCode());
            vo.setProcessName(design.getName());
            vo.setIcon(design.getIcon());
            vo.setIconColor(design.getIconColor());
            vo.setGroupId(design.getGroupId());
            vo.setFormJson(design.getFormJson());
            vo.setRemark(design.getRemark());
            vo.setVersion(design.getVersion());
            result.add(vo);
        }
        return result;
    }

    @Override
    public String startProcess(StartProcessDTO dto) {
        String key = dto.getProcessDefinitionKey();
        List<ActFlowDesign> designs = actFlowDesignMapper.selectActFlowDesignByCode(key);
        ActFlowDesign design = (designs != null && !designs.isEmpty()) ? designs.get(0) : null;
        if (design == null || design.getEnable() == null || design.getEnable() != 1) {
            throw new RuntimeException("流程不存在或未启用: " + key);
        }

        String businessKey = UUID.randomUUID().toString();

        // 自动标题：title_type=2时解析表达式，否则使用默认逻辑
        String processName;
        if (design.getTitleType() != null && design.getTitleType() == 2
                && StringUtils.isNotEmpty(design.getTitleExpression())) {
            Map<String, String> titleContext = buildTitleContext(design, dto.getFormData(), businessKey);
            processName = TitleExpressionUtil.evaluate(design.getTitleExpression(), titleContext);
            if (StringUtils.isEmpty(processName)) {
                processName = design.getName();
            }
        } else {
            processName = StringUtils.isNotEmpty(dto.getProcessName()) ? dto.getProcessName() : design.getName();
        }

        Map<String, Object> variables = extractAssigneeVariables(design.getProcessJson());

        // 将formData字段加入流程变量（供排他网关UEL条件表达式使用）
        if (dto.getFormData() != null) {
            for (Map.Entry<String, Object> entry : dto.getFormData().entrySet()) {
                Object value = entry.getValue();
                if (value instanceof String) {
                    try {
                        value = Integer.parseInt((String) value);
                    } catch (NumberFormatException e1) {
                        try {
                            value = Double.parseDouble((String) value);
                        } catch (NumberFormatException e2) {
                            // keep as string
                        }
                    }
                }
                variables.put(entry.getKey(), value);
            }
        }

        Authentication.setAuthenticatedUserId(SecurityUtils.getUsername());
        ProcessInstance processInstance = runtimeService.startProcessInstanceByKey(key, businessKey, variables);
        String processInstanceId = processInstance.getId();

        // 检查流程是否仍处于运行时（无审批节点的流程会瞬间完成，从ACT_RU移到ACT_HI）
        boolean stillRunning = true;
        try {
            runtimeService.createProcessInstanceQuery().processInstanceId(processInstanceId).singleResult();
        } catch (Exception e) {
            stillRunning = false;
        }
        if (stillRunning) {
            try { runtimeService.setProcessInstanceName(processInstanceId, processName); } catch (Exception ignored) {}
        }

        // P0-1: 将当前表单快照JSON存入流程变量，后续查看详情时使用快照而非最新formJson
        String formJsonSnapshot = design.getFormJson();
        String processJsonSnapshot = design.getProcessJson();
        WfFormVersion latestSnapshot = wfFormVersionMapper.selectLatestByDesignId(design.getId());
        if (latestSnapshot != null && StringUtils.isNotEmpty(latestSnapshot.getFormJson())) {
            formJsonSnapshot = latestSnapshot.getFormJson();
        }
        if (latestSnapshot != null && StringUtils.isNotEmpty(latestSnapshot.getProcessJson())) {
            processJsonSnapshot = latestSnapshot.getProcessJson();
        }
        if (stillRunning) {
            try { runtimeService.setVariable(processInstanceId, "_formJsonSnapshot", formJsonSnapshot); } catch (Exception ignored) {}
            try { runtimeService.setVariable(processInstanceId, "_processJsonSnapshot", processJsonSnapshot); } catch (Exception ignored) {}
        }

        saveStartFormData(businessKey, design.getFormJson(), dto.getFormData());

        // P1-1: 保存结构化表单数据
        saveStructuredFormData(processInstanceId, businessKey, design.getId(), design.getFormJson(), dto.getFormData(), "提交申请");

        // P1-2: 记录操作日志
        saveOperationLog("START", processInstanceId, null, businessKey, design.getId(), "发起流程: " + processName);

        // 通知第一个审批人
        try {
            List<Task> tasks = taskService.createTaskQuery().processInstanceId(processInstanceId).list();
            for (Task t : tasks) {
                if (t.getAssignee() != null) {
                    try {
                        Long userId = Long.parseLong(t.getAssignee());
                        notificationService.sendNotification(
                                userId,
                                "新审批任务: " + t.getName(),
                                "流程「" + processName + "」有待您审批的任务。",
                                "task_assign",
                                t.getId()
                        );
                    } catch (NumberFormatException ignored) {}
                }
            }
        } catch (Exception e) {
            log.warn("发送审批通知失败: {}", e.getMessage());
        }

        // 检查processJson中的cc节点，写入抄送记录
        try {
            String sender = SecurityUtils.getUsername();
            List<String[]> ccEntries = extractCcUsers(design.getProcessJson());
            for (String[] entry : ccEntries) {
                String ccNodeId = entry[0];
                String ccNodeName = entry[1];
                String ccUserId = entry[2];
                ActCcRecord record = new ActCcRecord();
                record.setProcessInstanceId(processInstanceId);
                record.setProcessName(processName);
                record.setTaskName(ccNodeName);
                record.setSenderId(sender);
                record.setReceiverId(ccUserId);
                record.setBusinessKey(businessKey);
                ccRecordService.insertCcRecord(record);
            }
        } catch (Exception e) {
            log.warn("写入抄送记录失败: {}", e.getMessage());
        }

        return businessKey;
    }

    private void saveStartFormData(String businessKey, String formJsonStr, Map<String, Object> formData) {
        if (StringUtils.isEmpty(formJsonStr) || formData == null || formData.isEmpty()) {
            return;
        }

        Map<String, String> fieldLabelMap = new HashMap<>();
        try {
            JSONObject formJson = JSON.parseObject(formJsonStr);
            JSONArray drawingList = formJson.getJSONArray("drawingList");
            if (drawingList != null) {
                extractFieldLabels(drawingList, fieldLabelMap);
            }
        } catch (Exception e) {
            log.warn("解析formJson失败: {}", e.getMessage());
        }

        List<ActWorkflowFormData> formDataList = new ArrayList<>();
        for (Map.Entry<String, Object> entry : formData.entrySet()) {
            ActWorkflowFormData fd = new ActWorkflowFormData();
            fd.setBusinessKey(businessKey);
            fd.setFormKey("start");
            fd.setControlId(entry.getKey());
            fd.setControlName(fieldLabelMap.getOrDefault(entry.getKey(), entry.getKey()));
            fd.setControlValue(entry.getValue() != null ? String.valueOf(entry.getValue()) : "");
            fd.setTaskNodeName("提交申请");
            fd.setCreateBy(SecurityUtils.getUsername());
            fd.setCreateTime(DateUtils.getNowDate());
            formDataList.add(fd);
        }

        if (!formDataList.isEmpty()) {
            actWorkflowFormDataService.insertActWorkflowFormDatas(formDataList);
        }
    }

    private void extractFieldLabels(JSONArray drawingList, Map<String, String> fieldLabelMap) {
        for (int i = 0; i < drawingList.size(); i++) {
            JSONObject item = drawingList.getJSONObject(i);
            String vModel = item.getString("vModel");
            String label = item.getString("label");
            if (StringUtils.isNotEmpty(vModel) && StringUtils.isNotEmpty(label)) {
                fieldLabelMap.put(vModel, label);
            }
            JSONArray children = item.getJSONArray("children");
            if (children != null) {
                extractFieldLabels(children, fieldLabelMap);
            }
        }
    }

    /**
     * 构建标题表达式的上下文变量
     */
    private Map<String, String> buildTitleContext(ActFlowDesign design, Map<String, Object> formData, String businessKey) {
        Map<String, String> context = new LinkedHashMap<>();

        // 内置变量
        try {
            SysUser currentUser = SecurityUtils.getLoginUser().getUser();
            context.put("发起人", currentUser.getNickName());
            SysDept dept = currentUser.getDept();
            context.put("部门", dept != null ? dept.getDeptName() : "");
        } catch (Exception e) {
            log.warn("获取用户信息失败: {}", e.getMessage());
        }
        context.put("日期", DateUtils.getDate());
        context.put("流程名", design.getName());
        context.put("编号", businessKey.length() >= 8 ? businessKey.substring(0, 8) : businessKey);

        // 表单字段变量：label → value
        if (formData != null && StringUtils.isNotEmpty(design.getFormJson())) {
            try {
                Map<String, String> vModelToLabel = new HashMap<>();
                JSONObject formJson = JSON.parseObject(design.getFormJson());
                JSONArray drawingList = formJson.getJSONArray("drawingList");
                if (drawingList != null) {
                    extractFieldLabels(drawingList, vModelToLabel);
                }
                for (Map.Entry<String, String> entry : vModelToLabel.entrySet()) {
                    Object value = formData.get(entry.getKey());
                    if (value != null) {
                        context.put(entry.getValue(), String.valueOf(value));
                    }
                }
            } catch (Exception e) {
                log.warn("解析表单字段构建标题上下文失败: {}", e.getMessage());
            }
        }

        return context;
    }

    @Override
    public List<MyApplicationVO> myApplications(String processName, String status, Integer pageNum, Integer pageSize) {
        String username = SecurityUtils.getUsername();
        List<HistoricProcessInstance> instances = historyService.createHistoricProcessInstanceQuery()
                .startedBy(username)
                .orderByProcessInstanceStartTime().desc()
                .list();

        Map<String, ActFlowDesign> designCache = new HashMap<>();
        List<MyApplicationVO> allFiltered = new ArrayList<>();
        for (HistoricProcessInstance hpi : instances) {
            String key = hpi.getProcessDefinitionKey();
            ActFlowDesign design = designCache.computeIfAbsent(key, k -> {
                List<ActFlowDesign> list = actFlowDesignMapper.selectActFlowDesignByCode(k);
                return (list != null && !list.isEmpty()) ? list.get(0) : null;
            });

            if (StringUtils.isNotEmpty(processName)) {
                String name = design != null ? design.getName() : key;
                if (!name.contains(processName)) {
                    continue;
                }
            }

            String instanceStatus;
            if (hpi.getEndTime() != null) {
                instanceStatus = "completed";
            } else {
                instanceStatus = "running";
            }

            if (StringUtils.isNotEmpty(status) && !status.equals(instanceStatus)) {
                continue;
            }

            MyApplicationVO vo = new MyApplicationVO();
            vo.setProcessInstanceId(hpi.getId());
            vo.setProcessDefinitionKey(key);
            vo.setProcessName(design != null ? design.getName() : key);
            vo.setBusinessKey(hpi.getBusinessKey());
            vo.setStartTime(hpi.getStartTime() != null ? DateUtils.parseDateToStr("yyyy-MM-dd HH:mm:ss", hpi.getStartTime()) : "");
            vo.setEndTime(hpi.getEndTime() != null ? DateUtils.parseDateToStr("yyyy-MM-dd HH:mm:ss", hpi.getEndTime()) : null);
            vo.setStatus(instanceStatus);

            if ("running".equals(instanceStatus)) {
                List<Task> tasks = taskService.createTaskQuery().processInstanceId(hpi.getId()).list();
                if (!tasks.isEmpty()) {
                    vo.setCurrentTaskName(tasks.stream().map(Task::getName).collect(Collectors.joining(", ")));
                }
            }

            if (design != null) {
                vo.setIcon(design.getIcon());
                vo.setIconColor(design.getIconColor());
            }

            allFiltered.add(vo);
        }

        if (pageNum != null && pageSize != null && pageNum > 0 && pageSize > 0) {
            int from = (pageNum - 1) * pageSize;
            int to = Math.min(from + pageSize, allFiltered.size());
            if (from >= allFiltered.size()) {
                return new ArrayList<>();
            }
            return allFiltered.subList(from, to);
        }
        return allFiltered;
    }

    @Override
    public long myApplicationsCount(String processName, String status) {
        String username = SecurityUtils.getUsername();
        List<HistoricProcessInstance> instances = historyService.createHistoricProcessInstanceQuery()
                .startedBy(username)
                .list();

        if (StringUtils.isEmpty(processName) && StringUtils.isEmpty(status)) {
            return instances.size();
        }

        Map<String, ActFlowDesign> designCache = new HashMap<>();
        long count = 0;
        for (HistoricProcessInstance hpi : instances) {
            String key = hpi.getProcessDefinitionKey();
            if (StringUtils.isNotEmpty(processName)) {
                ActFlowDesign design = designCache.computeIfAbsent(key, k -> {
                    List<ActFlowDesign> list = actFlowDesignMapper.selectActFlowDesignByCode(k);
                    return (list != null && !list.isEmpty()) ? list.get(0) : null;
                });
                String name = design != null ? design.getName() : key;
                if (!name.contains(processName)) {
                    continue;
                }
            }

            if (StringUtils.isNotEmpty(status)) {
                String instanceStatus = hpi.getEndTime() != null ? "completed" : "running";
                if (!status.equals(instanceStatus)) {
                    continue;
                }
            }
            count++;
        }
        return count;
    }

    @Override
    public List<AllProcessInstanceVO> allProcessInstances(String processName, String status, String starterName, String beginTime, String endTime, Integer pageNum, Integer pageSize) {
        List<HistoricProcessInstance> instances = historyService.createHistoricProcessInstanceQuery()
                .orderByProcessInstanceStartTime().desc()
                .list();

        Map<String, ActFlowDesign> designCache = new HashMap<>();
        Map<String, String> userNameCache = new HashMap<>();
        List<AllProcessInstanceVO> allFiltered = new ArrayList<>();

        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");

        for (HistoricProcessInstance hpi : instances) {
            String key = hpi.getProcessDefinitionKey();
            ActFlowDesign design = designCache.computeIfAbsent(key, k -> {
                List<ActFlowDesign> list = actFlowDesignMapper.selectActFlowDesignByCode(k);
                return (list != null && !list.isEmpty()) ? list.get(0) : null;
            });

            if (StringUtils.isNotEmpty(processName)) {
                String name = design != null ? design.getName() : key;
                if (!name.contains(processName)) {
                    continue;
                }
            }

            String instanceStatus = hpi.getEndTime() != null ? "completed" : "running";
            if (StringUtils.isNotEmpty(status) && !status.equals(instanceStatus)) {
                continue;
            }

            if (StringUtils.isNotEmpty(starterName)) {
                String startUser = hpi.getStartUserId();
                if (StringUtils.isEmpty(startUser)) continue;
                String nickName = userNameCache.computeIfAbsent(startUser, u -> {
                    try {
                        SysUser user = sysUserService.selectUserByUserName(u);
                        return user != null ? user.getNickName() : u;
                    } catch (Exception e) {
                        return u;
                    }
                });
                if (!nickName.contains(starterName) && !startUser.contains(starterName)) {
                    continue;
                }
            }

            if (StringUtils.isNotEmpty(beginTime) && hpi.getStartTime() != null) {
                try {
                    String startStr = sdf.format(hpi.getStartTime());
                    if (startStr.compareTo(beginTime) < 0) continue;
                } catch (Exception ignored) {}
            }
            if (StringUtils.isNotEmpty(endTime) && hpi.getStartTime() != null) {
                try {
                    String startStr = sdf.format(hpi.getStartTime());
                    if (startStr.compareTo(endTime) > 0) continue;
                } catch (Exception ignored) {}
            }

            AllProcessInstanceVO vo = new AllProcessInstanceVO();
            vo.setProcessInstanceId(hpi.getId());
            vo.setProcessName(design != null ? design.getName() : key);
            vo.setBusinessKey(hpi.getBusinessKey());
            vo.setStartTime(hpi.getStartTime() != null ? DateUtils.parseDateToStr("yyyy-MM-dd HH:mm:ss", hpi.getStartTime()) : "");
            vo.setEndTime(hpi.getEndTime() != null ? DateUtils.parseDateToStr("yyyy-MM-dd HH:mm:ss", hpi.getEndTime()) : null);
            vo.setStatus(instanceStatus);

            if (StringUtils.isNotEmpty(hpi.getStartUserId())) {
                vo.setStarterName(userNameCache.computeIfAbsent(hpi.getStartUserId(), u -> {
                    try {
                        SysUser user = sysUserService.selectUserByUserName(u);
                        return user != null ? user.getNickName() : u;
                    } catch (Exception e) {
                        return u;
                    }
                }));
            }

            if ("running".equals(instanceStatus)) {
                List<Task> tasks = taskService.createTaskQuery().processInstanceId(hpi.getId()).list();
                if (!tasks.isEmpty()) {
                    vo.setCurrentTaskName(tasks.stream().map(Task::getName).collect(Collectors.joining(", ")));
                    vo.setCurrentAssignee(tasks.stream()
                            .map(Task::getAssignee).filter(java.util.Objects::nonNull)
                            .map(a -> userNameCache.computeIfAbsent(a, u -> {
                                try {
                                    SysUser user = sysUserService.selectUserByUserName(u);
                                    return user != null ? user.getNickName() : u;
                                } catch (Exception e) { return u; }
                            }))
                            .collect(Collectors.joining(", ")));
                }
            }

            allFiltered.add(vo);
        }

        if (pageNum != null && pageSize != null && pageNum > 0 && pageSize > 0) {
            int from = (pageNum - 1) * pageSize;
            int to = Math.min(from + pageSize, allFiltered.size());
            if (from >= allFiltered.size()) {
                return new ArrayList<>();
            }
            return allFiltered.subList(from, to);
        }
        return allFiltered;
    }

    @Override
    public long allProcessInstancesCount(String processName, String status, String starterName, String beginTime, String endTime) {
        List<HistoricProcessInstance> instances = historyService.createHistoricProcessInstanceQuery()
                .list();

        if (StringUtils.isEmpty(processName) && StringUtils.isEmpty(status) && StringUtils.isEmpty(starterName) && StringUtils.isEmpty(beginTime) && StringUtils.isEmpty(endTime)) {
            return instances.size();
        }

        Map<String, ActFlowDesign> designCache = new HashMap<>();
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
        long count = 0;

        for (HistoricProcessInstance hpi : instances) {
            String key = hpi.getProcessDefinitionKey();
            if (StringUtils.isNotEmpty(processName)) {
                ActFlowDesign design = designCache.computeIfAbsent(key, k -> {
                    List<ActFlowDesign> list = actFlowDesignMapper.selectActFlowDesignByCode(k);
                    return (list != null && !list.isEmpty()) ? list.get(0) : null;
                });
                String name = design != null ? design.getName() : key;
                if (!name.contains(processName)) continue;
            }
            if (StringUtils.isNotEmpty(status)) {
                String instanceStatus = hpi.getEndTime() != null ? "completed" : "running";
                if (!status.equals(instanceStatus)) continue;
            }
            if (StringUtils.isNotEmpty(beginTime) && hpi.getStartTime() != null) {
                try {
                    if (sdf.format(hpi.getStartTime()).compareTo(beginTime) < 0) continue;
                } catch (Exception ignored) {}
            }
            if (StringUtils.isNotEmpty(endTime) && hpi.getStartTime() != null) {
                try {
                    if (sdf.format(hpi.getStartTime()).compareTo(endTime) > 0) continue;
                } catch (Exception ignored) {}
            }
            count++;
        }
        return count;
    }

    @Override
    public Map<String, Object> getFormDataByBusinessKey(String businessKey) {
        List<ActWorkflowFormData> formDataList = actWorkflowFormDataService.selectActWorkflowFormDataByBusinessKey(businessKey);
        String formJson = null;
        String processName = null;

        if (!formDataList.isEmpty()) {
            ActWorkflowFormData first = formDataList.get(0);
            List<HistoricProcessInstance> instances = historyService.createHistoricProcessInstanceQuery()
                    .processInstanceBusinessKey(businessKey)
                    .list();
            if (!instances.isEmpty()) {
                HistoricProcessInstance hpi = instances.get(0);
                String key = hpi.getProcessDefinitionKey();
                List<ActFlowDesign> designList = actFlowDesignMapper.selectActFlowDesignByCode(key);
                ActFlowDesign design = (designList != null && !designList.isEmpty()) ? designList.get(0) : null;

                // P0-1: 优先使用流程变量中的快照formJson
                String snapshot = null;
                if (hpi.getEndTime() == null) {
                    try {
                        ProcessInstance pi = runtimeService.createProcessInstanceQuery()
                                .processInstanceId(hpi.getId()).singleResult();
                        if (pi != null) {
                            Object sv = runtimeService.getVariable(pi.getId(), "_formJsonSnapshot");
                            if (sv instanceof String) snapshot = (String) sv;
                        }
                    } catch (Exception e) {
                        log.warn("读取流程变量快照失败: {}", e.getMessage());
                    }
                } else {
                    try {
                        org.activiti.engine.history.HistoricVariableInstance hv =
                                historyService.createHistoricVariableInstanceQuery()
                                        .processInstanceId(hpi.getId())
                                        .variableName("_formJsonSnapshot")
                                        .singleResult();
                        if (hv != null && hv.getValue() != null) {
                            snapshot = String.valueOf(hv.getValue());
                        }
                    } catch (Exception e) {
                        log.warn("读取历史变量快照失败: {}", e.getMessage());
                    }
                }

                formJson = snapshot != null ? snapshot : (design != null ? design.getFormJson() : null);
                processName = design != null ? design.getName() : key;
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("formJson", formJson);
        result.put("formData", formDataList);
        result.put("processName", processName);
        result.put("businessKey", businessKey);
        return result;
    }

    private Map<String, Object> extractAssigneeVariables(String processJsonStr) {
        Map<String, Object> variables = new HashMap<>();
        if (StringUtils.isEmpty(processJsonStr)) {
            return variables;
        }
        try {
            JSONObject processModel = JSON.parseObject(processJsonStr);
            JSONObject process = processModel.getJSONObject("process");
            if (process != null) {
                collectAssigneeVariables(process, variables);
            }
        } catch (Exception e) {
            log.warn("解析processJson提取审批人变量失败: {}", e.getMessage());
        }
        return variables;
    }

    @SuppressWarnings("unchecked")
    private void collectAssigneeVariables(JSONObject node, Map<String, Object> variables) {
        String type = node.getString("type");
        String id = node.getString("id");
        if ("approval".equals(type) && StringUtils.isNotEmpty(id)) {
            List<String> users = (List<String>) node.get("users");
            if (users != null && !users.isEmpty()) {
                variables.put(id + "Collection", users);
            }
            List<String> roles = (List<String>) node.get("roles");
            if (roles != null && !roles.isEmpty()) {
                variables.put(id + "Collection", roles);
            }
        }
        JSONObject next = node.getJSONObject("next");
        if (next != null) {
            collectAssigneeVariables(next, variables);
        }
        JSONArray branches = node.getJSONArray("branches");
        if (branches != null) {
            for (int i = 0; i < branches.size(); i++) {
                collectAssigneeVariables(branches.getJSONObject(i), variables);
            }
        }
    }

    private void saveStructuredFormData(String processInstanceId, String businessKey, Long designId, String formJsonStr, Map<String, Object> formData, String nodeName) {
        if (formData == null || formData.isEmpty()) return;

        Map<String, String[]> fieldMetaMap = new HashMap<>();
        try {
            JSONObject formJson = JSON.parseObject(formJsonStr);
            JSONArray drawingList = formJson.getJSONArray("drawingList");
            if (drawingList != null) {
                extractFieldMeta(drawingList, fieldMetaMap);
            }
        } catch (Exception e) {
            log.warn("解析formJson字段元数据失败: {}", e.getMessage());
        }

        List<WfFormData> list = new ArrayList<>();
        for (Map.Entry<String, Object> entry : formData.entrySet()) {
            WfFormData fd = new WfFormData();
            fd.setProcessInstanceId(processInstanceId);
            fd.setBusinessKey(businessKey);
            fd.setDesignId(designId);
            fd.setFieldKey(entry.getKey());
            String[] meta = fieldMetaMap.get(entry.getKey());
            if (meta != null) {
                fd.setFieldLabel(meta[0]);
                fd.setFieldType(meta[1]);
            }
            fd.setFieldValue(entry.getValue() != null ? String.valueOf(entry.getValue()) : "");
            fd.setNodeName(nodeName);
            fd.setOperator(SecurityUtils.getUsername());
            fd.setCreatedTime(new Date());
            list.add(fd);
        }
        if (!list.isEmpty()) {
            wfFormDataMapper.batchInsert(list);
        }
    }

    private void extractFieldMeta(JSONArray drawingList, Map<String, String[]> fieldMetaMap) {
        for (int i = 0; i < drawingList.size(); i++) {
            JSONObject item = drawingList.getJSONObject(i);
            String vModel = item.getString("vModel");
            if (StringUtils.isNotEmpty(vModel)) {
                String label = item.getString("label");
                String tag = item.getString("tag");
                String type = item.getString("type");
                fieldMetaMap.put(vModel, new String[]{label != null ? label : vModel, tag != null ? tag : (type != null ? type : "")});
            }
            JSONArray children = item.getJSONArray("children");
            if (children != null) {
                extractFieldMeta(children, fieldMetaMap);
            }
        }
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
            logEntry.setCreatedTime(new Date());
            wfOperationLogMapper.insert(logEntry);
        } catch (Exception e) {
            log.warn("记录操作日志失败: {}", e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private List<String[]> extractCcUsers(String processJsonStr) {
        List<String[]> result = new ArrayList<>();
        if (StringUtils.isEmpty(processJsonStr)) return result;
        try {
            JSONObject processModel = JSON.parseObject(processJsonStr);
            JSONObject process = processModel.getJSONObject("process");
            if (process != null) {
                collectCcUsers(process, result);
            }
        } catch (Exception e) {
            log.warn("解析processJson提取抄送用户失败: {}", e.getMessage());
        }
        return result;
    }

    @SuppressWarnings("unchecked")
    private void collectCcUsers(JSONObject node, List<String[]> result) {
        String type = node.getString("type");
        String id = node.getString("id");
        String name = node.getString("name");
        if ("cc".equals(type)) {
            List<String> users = (List<String>) node.get("users");
            if (users != null) {
                for (String userId : users) {
                    result.add(new String[]{id, name != null ? name : "抄送", userId});
                }
            }
        }
        JSONObject next = node.getJSONObject("next");
        if (next != null) {
            collectCcUsers(next, result);
        }
        JSONArray branches = node.getJSONArray("branches");
        if (branches != null) {
            for (int i = 0; i < branches.size(); i++) {
                collectCcUsers(branches.getJSONObject(i), result);
            }
        }
    }
}
