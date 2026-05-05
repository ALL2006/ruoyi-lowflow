package com.ruoyi.activiti.controller;

import com.ruoyi.activiti.domain.ActFlowDesign;
import com.ruoyi.activiti.domain.WfNodeFieldPermission;
import com.ruoyi.activiti.mapper.WfFormDataMapper;
import com.ruoyi.activiti.mapper.WfNodeFieldPermissionMapper;
import com.ruoyi.activiti.mapper.WfOperationLogMapper;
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
import java.util.Map;

@RestController
@RequestMapping("/activiti/design")
public class FlowDesignController extends BaseController {
    private static final Logger log = LoggerFactory.getLogger(FlowDesignController.class);

    @Autowired
    private IActFlowDesignService actFlowDesignService;

    @Autowired
    private WfNodeFieldPermissionMapper fieldPermissionMapper;

    @Autowired
    private WfFormDataMapper wfFormDataMapper;

    @Autowired
    private WfOperationLogMapper wfOperationLogMapper;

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

    @PreAuthorize("@ss.hasPermi('flow:design:save')")
    @PostMapping("/field-permission/save")
    public AjaxResult saveFieldPermissions(@RequestBody Map<String, Object> params) {
        Long designId = Long.valueOf(params.get("designId").toString());
        String nodeId = (String) params.get("nodeId");
        List<Map<String, Object>> permissions = (List<Map<String, Object>>) params.get("permissions");

        fieldPermissionMapper.deleteByDesignIdAndNode(designId, nodeId);

        if (permissions != null && !permissions.isEmpty()) {
            List<WfNodeFieldPermission> list = new java.util.ArrayList<>();
            for (Map<String, Object> p : permissions) {
                WfNodeFieldPermission item = new WfNodeFieldPermission();
                item.setDesignId(designId);
                item.setNodeId(nodeId);
                item.setFieldKey((String) p.get("fieldKey"));
                item.setPermission(Integer.valueOf(p.get("permission").toString()));
                list.add(item);
            }
            fieldPermissionMapper.batchInsert(list);
        }
        return AjaxResult.success();
    }

    @PreAuthorize("@ss.hasPermi('flow:design:query')")
    @GetMapping("/field-permission/list")
    public AjaxResult listFieldPermissions(@RequestParam("designId") Long designId,
                                            @RequestParam(value = "nodeId", required = false) String nodeId) {
        if (nodeId != null && !nodeId.isEmpty()) {
            return AjaxResult.success(fieldPermissionMapper.selectByDesignIdAndNode(designId, nodeId));
        }
        return AjaxResult.success(fieldPermissionMapper.selectByDesignId(designId));
    }

    // ======== P1-1: 统计接口 ========

    @PreAuthorize("@ss.hasPermi('flow:design:query')")
    @GetMapping("/stats/count")
    public AjaxResult statsByDesign(@RequestParam("designId") Long designId) {
        List<Map<String, Object>> stats = wfFormDataMapper.countByDesignId(designId);
        return AjaxResult.success(stats);
    }

    @PreAuthorize("@ss.hasPermi('flow:design:query')")
    @GetMapping("/stats/field")
    public AjaxResult fieldStats(@RequestParam("designId") Long designId,
                                 @RequestParam("fieldKey") String fieldKey) {
        List<Map<String, Object>> stats = wfFormDataMapper.fieldStats(designId, fieldKey);
        return AjaxResult.success(stats);
    }

    // ======== P1-2: 操作日志查询 ========

    @GetMapping("/operation-log/list")
    public AjaxResult operationLogs(@RequestParam("businessKey") String businessKey) {
        return AjaxResult.success(wfOperationLogMapper.selectByBusinessKey(businessKey));
    }

    @GetMapping("/operation-log/recent")
    public AjaxResult recentOperationLogs(@RequestParam(value = "limit", defaultValue = "50") int limit) {
        return AjaxResult.success(wfOperationLogMapper.selectRecent(limit));
    }

    // ======== P2: 从模板创建 ========

    @PreAuthorize("@ss.hasPermi('flow:design:save')")
    @Log(title = "从模板创建流程", businessType = BusinessType.INSERT)
    @PostMapping("/clone")
    public AjaxResult cloneFromTemplate(@RequestBody Map<String, Object> params) {
        Long templateId = Long.valueOf(params.get("templateId").toString());
        String newName = (String) params.get("newName");
        String newCode = (String) params.get("newCode");
        ActFlowDesign clone = actFlowDesignService.cloneFromTemplate(templateId, newName, newCode);
        return AjaxResult.success("创建成功", clone.getId());
    }
}
