package com.ruoyi.activiti.service;

import com.github.pagehelper.Page;
import com.ruoyi.activiti.domain.dto.ActWorkflowFormDataDTO;
import com.ruoyi.activiti.domain.dto.ActTaskDTO;
import com.ruoyi.activiti.domain.dto.TaskApprovalDTO;
import com.ruoyi.activiti.domain.dto.TaskRejectDTO;
import com.ruoyi.activiti.domain.dto.TaskTransferDTO;
import com.ruoyi.common.core.page.PageDomain;

import java.text.ParseException;
import java.util.List;

public interface IActTaskService {
    public Page<ActTaskDTO> selectProcessDefinitionList(PageDomain pageDomain);
    Page<ActTaskDTO> getMyTodoTasks(Integer pageNum, Integer pageSize);
    public List<String>formDataShow(String taskID);
    public int formDataSave(String taskID, List<ActWorkflowFormDataDTO> awfs) throws ParseException;
    public int approveTask(String taskID, TaskApprovalDTO dto) throws ParseException;
    public void rejectTask(String taskID, TaskRejectDTO dto);
    public void transferTask(String taskID, TaskTransferDTO dto);

    public java.util.Map<String, Object> getStartFormData(String taskID);
}
