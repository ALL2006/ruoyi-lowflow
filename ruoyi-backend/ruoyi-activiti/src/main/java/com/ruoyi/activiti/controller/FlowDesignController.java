package com.ruoyi.activiti.controller;

import com.ruoyi.activiti.domain.ActFlowDesign;
import com.ruoyi.activiti.service.IActFlowDesignService;
import com.ruoyi.activiti.util.XssCleanUtil;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/activiti/design")
public class FlowDesignController extends BaseController {
    private static final Logger log = LoggerFactory.getLogger(FlowDesignController.class);

    @Autowired
    private IActFlowDesignService actFlowDesignService;

    @PreAuthorize("@ss.hasPermi('flow:design:list')")
    @GetMapping("/list")
    public TableDataInfo list(ActFlowDesign actFlowDesign) {
        startPage();
        List<ActFlowDesign> list = actFlowDesignService.selectActFlowDesignList(actFlowDesign);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('flow:design:query')")
    @GetMapping("/load/{id}")
    public AjaxResult load(@PathVariable("id") Long id) {
        return AjaxResult.success(actFlowDesignService.selectActFlowDesignById(id));
    }

    @PreAuthorize("@ss.hasPermi('flow:design:save')")
    @Log(title = "保存流程设计", businessType = BusinessType.INSERT)
    @PostMapping("/save")
    public AjaxResult save(@RequestBody ActFlowDesign actFlowDesign) {
        actFlowDesign.setProcessJson(XssCleanUtil.clean(actFlowDesign.getProcessJson()));
        actFlowDesign.setFormJson(XssCleanUtil.clean(actFlowDesign.getFormJson()));
        if (actFlowDesign.getId() != null) {
            return toAjax(actFlowDesignService.updateActFlowDesign(actFlowDesign));
        }
        int rows = actFlowDesignService.insertActFlowDesign(actFlowDesign);
        if (rows > 0) {
            return AjaxResult.success("保存成功", actFlowDesign.getId());
        }
        return AjaxResult.error("保存失败");
    }

    @PreAuthorize("@ss.hasPermi('flow:design:deploy')")
    @Log(title = "部署流程设计", businessType = BusinessType.INSERT)
    @PostMapping("/deploy")
    public AjaxResult deploy(@RequestParam("id") Long id) {
        ActFlowDesign design = actFlowDesignService.selectActFlowDesignById(id);
        if (design == null) {
            return AjaxResult.error("流程设计不存在");
        }
        if (design.getProcessJson() == null || design.getProcessJson().trim().isEmpty()) {
            return AjaxResult.error("请先在流程设计中设计流程后再发布");
        }
        try {
            actFlowDesignService.deployFlowDesign(id);
            return AjaxResult.success("部署成功");
        } catch (Exception e) {
            Throwable root = e;
            while (root.getCause() != null) root = root.getCause();
            log.error("部署失败, designId={}", id, e);
            String msg = root.getMessage();
            if (msg != null && msg.length() > 200) {
                msg = msg.substring(0, 200) + "...";
            }
            return AjaxResult.error("部署失败: " + msg);
        }
    }

    @PreAuthorize("@ss.hasPermi('flow:design:remove')")
    @Log(title = "删除流程设计", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long id) {
        return toAjax(actFlowDesignService.deleteActFlowDesignById(id));
    }
}
