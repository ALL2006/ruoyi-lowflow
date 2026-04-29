package com.ruoyi.activiti.controller;

import com.ruoyi.activiti.domain.ActFlowDesign;
import com.ruoyi.activiti.service.IActFlowDesignService;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/activiti/design")
public class FlowDesignController extends BaseController {

    @Autowired
    private IActFlowDesignService actFlowDesignService;

    @GetMapping("/list")
    public TableDataInfo list(ActFlowDesign actFlowDesign) {
        startPage();
        List<ActFlowDesign> list = actFlowDesignService.selectActFlowDesignList(actFlowDesign);
        return getDataTable(list);
    }

    @GetMapping("/load/{id}")
    public AjaxResult load(@PathVariable("id") Long id) {
        return AjaxResult.success(actFlowDesignService.selectActFlowDesignById(id));
    }

    @Log(title = "保存流程设计", businessType = BusinessType.INSERT)
    @PostMapping("/save")
    public AjaxResult save(@RequestBody ActFlowDesign actFlowDesign) {
        if (actFlowDesign.getId() != null) {
            return toAjax(actFlowDesignService.updateActFlowDesign(actFlowDesign));
        }
        return toAjax(actFlowDesignService.insertActFlowDesign(actFlowDesign));
    }

    @Log(title = "部署流程设计", businessType = BusinessType.INSERT)
    @PostMapping("/deploy")
    public AjaxResult deploy(@RequestParam("id") Long id) {
        try {
            actFlowDesignService.deployFlowDesign(id);
            return AjaxResult.success("部署成功");
        } catch (Exception e) {
            return AjaxResult.error("部署失败: " + e.getMessage());
        }
    }

    @Log(title = "删除流程设计", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long id) {
        return toAjax(actFlowDesignService.deleteActFlowDesignById(id));
    }
}
