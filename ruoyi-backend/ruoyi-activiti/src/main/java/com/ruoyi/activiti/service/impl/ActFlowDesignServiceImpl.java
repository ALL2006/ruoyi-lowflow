package com.ruoyi.activiti.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lowflow.pojo.ProcessModel;
import com.ruoyi.activiti.domain.ActFlowDesign;
import com.ruoyi.activiti.mapper.ActFlowDesignMapper;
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

import java.util.Date;
import java.util.List;

@Service
public class ActFlowDesignServiceImpl implements IActFlowDesignService {

    private static final Logger log = LoggerFactory.getLogger(ActFlowDesignServiceImpl.class);

    @Autowired
    private ActFlowDesignMapper actFlowDesignMapper;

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
        return actFlowDesignMapper.updateActFlowDesign(actFlowDesign);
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
}
