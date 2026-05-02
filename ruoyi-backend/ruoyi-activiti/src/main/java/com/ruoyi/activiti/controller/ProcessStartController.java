package com.ruoyi.activiti.controller;

import com.ruoyi.activiti.domain.dto.StartProcessDTO;
import com.ruoyi.activiti.domain.vo.AllProcessInstanceVO;
import com.ruoyi.activiti.domain.vo.DeployedProcessVO;
import com.ruoyi.activiti.domain.vo.MyApplicationVO;
import com.ruoyi.activiti.service.IProcessStartService;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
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
    public TableDataInfo myApplications(@RequestParam(required = false) String processName,
                                         @RequestParam(required = false) String status) {
        Integer pageNum = null;
        Integer pageSize = null;
        try {
            com.ruoyi.common.core.page.PageDomain pageDomain = com.ruoyi.common.core.page.TableSupport.buildPageRequest();
            if (pageDomain.getPageNum() != null && pageDomain.getPageSize() != null) {
                pageNum = pageDomain.getPageNum();
                pageSize = pageDomain.getPageSize();
            }
        } catch (Exception ignored) {
        }

        long total = processStartService.myApplicationsCount(processName, status);
        List<MyApplicationVO> list = processStartService.myApplications(processName, status, pageNum, pageSize);

        TableDataInfo rspData = new TableDataInfo();
        rspData.setCode(200);
        rspData.setMsg("查询成功");
        rspData.setRows(list);
        rspData.setTotal(total);
        return rspData;
    }

    @PreAuthorize("@ss.hasPermi('process:application:query')")
    @GetMapping("/formData/{businessKey}")
    public AjaxResult getFormData(@PathVariable("businessKey") String businessKey) {
        Map<String, Object> data = processStartService.getFormDataByBusinessKey(businessKey);
        return AjaxResult.success(data);
    }

    @PreAuthorize("@ss.hasPermi('process:dashboard:query')")
    @GetMapping("/allInstances")
    public TableDataInfo allInstances(@RequestParam(required = false) String processName,
                                       @RequestParam(required = false) String status,
                                       @RequestParam(required = false) String starterName,
                                       @RequestParam(required = false) String beginTime,
                                       @RequestParam(required = false) String endTime) {
        Integer pageNum = null;
        Integer pageSize = null;
        try {
            com.ruoyi.common.core.page.PageDomain pageDomain = com.ruoyi.common.core.page.TableSupport.buildPageRequest();
            if (pageDomain.getPageNum() != null && pageDomain.getPageSize() != null) {
                pageNum = pageDomain.getPageNum();
                pageSize = pageDomain.getPageSize();
            }
        } catch (Exception ignored) {
        }

        long total = processStartService.allProcessInstancesCount(processName, status, starterName, beginTime, endTime);
        List<AllProcessInstanceVO> list = processStartService.allProcessInstances(processName, status, starterName, beginTime, endTime, pageNum, pageSize);

        TableDataInfo rspData = new TableDataInfo();
        rspData.setCode(200);
        rspData.setMsg("查询成功");
        rspData.setRows(list);
        rspData.setTotal(total);
        return rspData;
    }
}
