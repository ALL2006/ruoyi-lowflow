package com.ruoyi.activiti.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lowflow.pojo.ProcessModel;
import com.ruoyi.activiti.domain.ActFlowDesign;
import com.ruoyi.activiti.domain.WfFormVersion;
import com.ruoyi.activiti.mapper.ActFlowDesignMapper;
import com.ruoyi.activiti.mapper.WfFormVersionMapper;
import com.ruoyi.activiti.service.IActFlowDesignService;
import com.ruoyi.activiti.util.XssCleanUtil;
import com.ruoyi.common.utils.SecurityUtils;
import org.activiti.bpmn.model.BpmnModel;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.repository.Deployment;
import org.activiti.bpmn.converter.BpmnXMLConverter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class ActFlowDesignServiceImpl implements IActFlowDesignService {

    private static final Logger log = LoggerFactory.getLogger(ActFlowDesignServiceImpl.class);

    @Autowired
    private ActFlowDesignMapper actFlowDesignMapper;

    @Autowired
    private WfFormVersionMapper wfFormVersionMapper;

    @Autowired
    private RepositoryService repositoryService;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public ActFlowDesign selectActFlowDesignById(Long id) {
        return actFlowDesignMapper.selectActFlowDesignById(id);
    }

    @Override
    public List<ActFlowDesign> selectActFlowDesignList(ActFlowDesign actFlowDesign) {
        return actFlowDesignMapper.selectActFlowDesignList(actFlowDesign);
    }

    @Override
    public int insertActFlowDesign(ActFlowDesign actFlowDesign) {
        actFlowDesign.setCreateBy(SecurityUtils.getUsername());
        actFlowDesign.setCreateTime(new Date());
        if (actFlowDesign.getEnable() == null) {
            actFlowDesign.setEnable(1);
        }
        if (actFlowDesign.getVersion() == null) {
            actFlowDesign.setVersion(1);
        }
        if (actFlowDesign.getSort() == null) {
            actFlowDesign.setSort(0);
        }
        return actFlowDesignMapper.insertActFlowDesign(actFlowDesign);
    }

    @Override
    public int updateActFlowDesign(ActFlowDesign actFlowDesign) {
        actFlowDesign.setUpdateBy(SecurityUtils.getUsername());
        actFlowDesign.setUpdateTime(new Date());
        int rows = actFlowDesignMapper.updateActFlowDesign(actFlowDesign);
        if (rows == 0 && actFlowDesign.getVersion() != null) {
            throw new RuntimeException("数据已被其他人修改，请刷新后重试");
        }
        return rows;
    }

    @Override
    public int deleteActFlowDesignById(Long id) {
        return actFlowDesignMapper.deleteActFlowDesignById(id);
    }

    @Override
    public void deployFlowDesign(Long id) {
        ActFlowDesign design = actFlowDesignMapper.selectActFlowDesignById(id);
        if (design == null) {
            throw new RuntimeException("流程设计不存在");
        }

        // P0-1: 部署前保存表单快照
        saveFormSnapshot(design);

        try {
            String processJson = XssCleanUtil.clean(design.getProcessJson());
            ProcessModel processModel = objectMapper.readValue(processJson, ProcessModel.class);
            if (processModel.getCode() == null) {
                processModel.setCode(design.getCode());
            }
            String code = processModel.getCode();
            if (code != null && !code.isEmpty() && Character.isDigit(code.charAt(0))) {
                processModel.setCode("flow_" + code);
            }
            if (processModel.getName() == null) {
                processModel.setName(design.getName());
            }
            log.info("开始转换BPMN，流程编码: {}, 流程名称: {}", processModel.getCode(), processModel.getName());
            Set<String> fieldNames = extractFieldNames(design.getFormJson());
            processModel.injectAllowedFields(fieldNames);
            log.info("从formJson提取到{}个字段作为UEL白名单", fieldNames.size());
            BpmnModel bpmnModel;
            try {
                bpmnModel = processModel.toBpmnModel();
                log.info("toBpmnModel完成，进程数: {}", bpmnModel.getProcesses().size());
            } catch (Exception ex) {
                throw new RuntimeException("toBpmnModel失败: " + ex.getMessage(), ex);
            }
            byte[] xmlBytes;
            try {
                xmlBytes = new BpmnXMLConverter().convertToXML(bpmnModel);
            } catch (Exception ex) {
                Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                log.error("convertToXML失败", ex);
                throw new RuntimeException("convertToXML失败: " + cause.getMessage(), ex);
            }
            String xmlString = new String(xmlBytes, "UTF-8");
            Deployment deployment = repositoryService.createDeployment()
                    .name(design.getName())
                    .addString(design.getCode() + ".bpmn20.xml", xmlString)
                    .deploy();
            log.info("流程设计[{}]部署成功，部署ID: {}", design.getName(), deployment.getId());
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.error("流程设计部署失败", e);
            throw new RuntimeException("流程设计部署失败: " + e.getMessage());
        }
    }

    private Set<String> extractFieldNames(String formJson) {
        Set<String> names = new HashSet<>();
        if (!StringUtils.hasText(formJson)) {
            return names;
        }
        try {
            JSONObject json = JSON.parseObject(formJson);
            JSONArray drawingList = json.getJSONArray("drawingList");
            if (drawingList != null) {
                collectFieldNames(drawingList, names);
            }
        } catch (Exception e) {
            log.warn("解析formJson提取字段名失败: {}", e.getMessage());
        }
        return names;
    }

    private void collectFieldNames(JSONArray items, Set<String> names) {
        for (int i = 0; i < items.size(); i++) {
            JSONObject item = items.getJSONObject(i);
            String vModel = item.getString("vModel");
            if (vModel != null && !vModel.isEmpty()) {
                names.add(vModel);
            }
            JSONArray children = item.getJSONArray("children");
            if (children != null) {
                collectFieldNames(children, names);
            }
        }
    }

    private void saveFormSnapshot(ActFlowDesign design) {
        int currentVersion = design.getVersion() != null ? design.getVersion() : 1;

        WfFormVersion snapshot = new WfFormVersion();
        snapshot.setDesignId(design.getId());
        snapshot.setVersion(currentVersion);
        snapshot.setFormJson(design.getFormJson());
        snapshot.setProcessJson(design.getProcessJson());
        snapshot.setCreatedBy(SecurityUtils.getUsername());
        snapshot.setCreatedTime(new Date());
        wfFormVersionMapper.insert(snapshot);

        // 不手动改version，Mapper XML 已用 version = version + 1 自动递增
        actFlowDesignMapper.updateActFlowDesign(design);
    }

    @Override
    public ActFlowDesign cloneFromTemplate(Long templateId, String newName, String newCode) {
        ActFlowDesign template = actFlowDesignMapper.selectActFlowDesignById(templateId);
        if (template == null || template.getIsTemplate() == null || template.getIsTemplate() != 1) {
            throw new RuntimeException("模板不存在或不是模板");
        }

        ActFlowDesign clone = new ActFlowDesign();
        clone.setCode(newCode != null ? newCode : "flow_" + System.currentTimeMillis());
        clone.setName(newName != null ? newName : template.getName() + " (副本)");
        clone.setIcon(template.getIcon());
        clone.setIconColor(template.getIconColor());
        clone.setGroupId(template.getGroupId());
        clone.setAdmins(template.getAdmins());
        clone.setRemark(template.getRemark());
        clone.setProcessJson(template.getProcessJson());
        clone.setFormJson(template.getFormJson());
        clone.setEnable(1);
        clone.setVersion(1);
        clone.setSort(0);
        clone.setIsTemplate(0);

        // 复制高级设置
        clone.setWithdrawEnabled(template.getWithdrawEnabled());
        clone.setWithdrawDays(template.getWithdrawDays());
        clone.setTitleType(template.getTitleType());
        clone.setTitleExpression(template.getTitleExpression());
        clone.setPrintEnabled(template.getPrintEnabled());
        clone.setDuplicateHandler(template.getDuplicateHandler());

        insertActFlowDesign(clone);
        return clone;
    }
}
