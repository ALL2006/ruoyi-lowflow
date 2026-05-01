package com.ruoyi.activiti.mapper;

import com.ruoyi.activiti.domain.ActFlowDesign;

import java.util.List;

public interface ActFlowDesignMapper {

    ActFlowDesign selectActFlowDesignById(Long id);

    List<ActFlowDesign> selectActFlowDesignByCode(String code);

    List<ActFlowDesign> selectActFlowDesignList(ActFlowDesign actFlowDesign);

    int insertActFlowDesign(ActFlowDesign actFlowDesign);

    int updateActFlowDesign(ActFlowDesign actFlowDesign);

    int deleteActFlowDesignById(Long id);
}
