package com.ruoyi.activiti.service;

import com.ruoyi.activiti.domain.dto.StartProcessDTO;
import com.ruoyi.activiti.domain.vo.DeployedProcessVO;
import com.ruoyi.activiti.domain.vo.MyApplicationVO;

import java.util.List;
import java.util.Map;

public interface IProcessStartService {

    List<DeployedProcessVO> listDeployableProcesses();

    String startProcess(StartProcessDTO dto);

    List<MyApplicationVO> myApplications(String processName, String status, Integer pageNum, Integer pageSize);

    long myApplicationsCount(String processName, String status);

    Map<String, Object> getFormDataByBusinessKey(String businessKey);
}
