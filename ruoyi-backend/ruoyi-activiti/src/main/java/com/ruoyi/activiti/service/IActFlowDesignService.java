package com.ruoyi.activiti.service;

import com.ruoyi.activiti.domain.ActFlowDesign;

import java.util.List;

public interface IActFlowDesignService {

    ActFlowDesign selectActFlowDesignById(Long id);

    List<ActFlowDesign> selectActFlowDesignList(ActFlowDesign actFlowDesign);

    int insertActFlowDesign(ActFlowDesign actFlowDesign);

    int updateActFlowDesign(ActFlowDesign actFlowDesign);

    int deleteActFlowDesignById(Long id);

    void deployFlowDesign(Long id);

    ActFlowDesign cloneFromTemplate(Long templateId, String newName, String newCode);
}
