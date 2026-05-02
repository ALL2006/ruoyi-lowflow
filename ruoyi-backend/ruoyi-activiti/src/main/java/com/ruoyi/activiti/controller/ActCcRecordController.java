package com.ruoyi.activiti.controller;

import com.ruoyi.activiti.domain.ActCcRecord;
import com.ruoyi.activiti.service.IActCcRecordService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cc")
public class ActCcRecordController extends BaseController {

    @Autowired
    private IActCcRecordService ccRecordService;

    @GetMapping("/myList")
    public TableDataInfo myList() {
        startPage();
        String userId = String.valueOf(SecurityUtils.getLoginUser().getUser().getUserId());
        List<ActCcRecord> list = ccRecordService.getCcRecordsByReceiver(userId);
        return getDataTable(list);
    }

    @GetMapping("/unreadCount")
    public AjaxResult unreadCount() {
        String userId = String.valueOf(SecurityUtils.getLoginUser().getUser().getUserId());
        return AjaxResult.success(ccRecordService.getUnreadCount(userId));
    }

    @PutMapping("/read/{id}")
    public AjaxResult markAsRead(@PathVariable Long id) {
        String userId = String.valueOf(SecurityUtils.getLoginUser().getUser().getUserId());
        return AjaxResult.success(ccRecordService.markAsRead(id, userId));
    }

    @PutMapping("/readAll")
    public AjaxResult markAllAsRead() {
        String userId = String.valueOf(SecurityUtils.getLoginUser().getUser().getUserId());
        ccRecordService.markAllAsRead(userId);
        return AjaxResult.success();
    }
}
