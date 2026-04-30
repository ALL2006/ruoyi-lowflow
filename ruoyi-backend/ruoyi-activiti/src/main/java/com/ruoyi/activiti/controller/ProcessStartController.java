package com.ruoyi.activiti.controller;

import com.ruoyi.activiti.domain.dto.StartProcessDTO;
import com.ruoyi.activiti.domain.vo.DeployedProcessVO;
import com.ruoyi.activiti.domain.vo.MyApplicationVO;
import com.ruoyi.activiti.service.IProcessStartService;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/process/start")
public class ProcessStartController extends BaseController {

    @Autowired
    private IProcessStartService processStartService;

    @PreAuthorize("@ss.hasPermi('process:start:list')")
    @GetMapping("/list")
    public AjaxResult listDeployableProcesses() {
        List<DeployedProcessVO> list = processStartService.listDeployableProcesses();
        return AjaxResult.success(list);
    }

    @PreAuthorize("@ss.hasPermi('process:start:add')")
    @Log(title = "发起流程", businessType = BusinessType.INSERT)
    @PostMapping("/submit")
    public AjaxResult startProcess(@RequestBody StartProcessDTO dto) {
        try {
            String businessKey = processStartService.startProcess(dto);
            return AjaxResult.success("流程发起成功", businessKey);
        } catch (Exception e) {
            logger.error("发起流程失败", e);
            return AjaxResult.error("发起流程失败: " + e.getMessage());
        }
    }

    @PreAuthorize("@ss.hasPermi('process:application:list')")
    @GetMapping("/myApplications")
    public AjaxResult myApplications(@RequestParam(required = false) String processName,
                                     @RequestParam(required = false) String status) {
        List<MyApplicationVO> list = processStartService.myApplications(processName, status);
        return AjaxResult.success(list);
    }

    @PreAuthorize("@ss.hasPermi('process:application:query')")
    @GetMapping("/formData/{businessKey}")
    public AjaxResult getFormData(@PathVariable("businessKey") String businessKey) {
        Map<String, Object> data = processStartService.getFormDataByBusinessKey(businessKey);
        return AjaxResult.success(data);
    }
}
