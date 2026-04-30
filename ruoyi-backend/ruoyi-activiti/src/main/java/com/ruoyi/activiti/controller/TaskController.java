package com.ruoyi.activiti.controller;


import com.github.pagehelper.Page;
import com.ruoyi.activiti.domain.dto.ActTaskDTO;
import com.ruoyi.activiti.domain.dto.ActWorkflowFormDataDTO;
import com.ruoyi.activiti.domain.dto.TaskApprovalDTO;
import com.ruoyi.activiti.domain.dto.TaskRejectDTO;
import com.ruoyi.activiti.domain.dto.TaskTransferDTO;
import com.ruoyi.activiti.service.IActTaskService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.text.ParseException;
import java.util.List;


@RestController
@RequestMapping("/task")
public class TaskController extends BaseController {

    @Autowired
    private IActTaskService actTaskService;


    @PreAuthorize("@ss.hasPermi('task:list')")
    @GetMapping(value = "/list")
    public TableDataInfo getTasks(@RequestParam(defaultValue = "1") Integer pageNum,
                                  @RequestParam(defaultValue = "10") Integer pageSize) {
        startPage();
        Page<ActTaskDTO> result = actTaskService.getMyTodoTasks(pageNum, pageSize);
        return getDataTable(result);
    }


    @PreAuthorize("@ss.hasPermi('task:edit')")
    @GetMapping(value = "/formDataShow/{taskID}")
    public AjaxResult formDataShow(@PathVariable("taskID") String taskID) {
        return AjaxResult.success(actTaskService.formDataShow(taskID));
    }

    @PreAuthorize("@ss.hasPermi('task:edit')")
    @PostMapping(value = "/formDataSave/{taskID}")
    public AjaxResult formDataSave(@PathVariable("taskID") String taskID,
                                   @RequestBody List<ActWorkflowFormDataDTO> formData) throws ParseException {
        return toAjax(actTaskService.formDataSave(taskID, formData));
    }

    @PreAuthorize("@ss.hasPermi('task:edit')")
    @PostMapping(value = "/approve/{taskID}")
    public AjaxResult approveTask(@PathVariable("taskID") String taskID,
                                  @RequestBody TaskApprovalDTO dto) throws ParseException {
        return toAjax(actTaskService.approveTask(taskID, dto));
    }

    @PreAuthorize("@ss.hasPermi('task:list')")
    @GetMapping(value = "/startFormData/{taskID}")
    public AjaxResult getStartFormData(@PathVariable("taskID") String taskID) {
        return AjaxResult.success(actTaskService.getStartFormData(taskID));
    }

    @PreAuthorize("@ss.hasPermi('task:edit')")
    @PostMapping(value = "/reject/{taskID}")
    public AjaxResult rejectTask(@PathVariable("taskID") String taskID,
                                 @RequestBody TaskRejectDTO dto) {
        actTaskService.rejectTask(taskID, dto);
        return AjaxResult.success("退回成功");
    }

    @PreAuthorize("@ss.hasPermi('task:edit')")
    @PostMapping(value = "/transfer/{taskID}")
    public AjaxResult transferTask(@PathVariable("taskID") String taskID,
                                   @RequestBody TaskTransferDTO dto) {
        actTaskService.transferTask(taskID, dto);
        return AjaxResult.success("转办成功");
    }

}
