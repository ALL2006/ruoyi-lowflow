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
        String username = SecurityUtils.getUsername();
        List<ActCcRecord> list = ccRecordService.getCcRecordsByReceiver(username);
        return getDataTable(list);
    }

    @GetMapping("/unreadCount")
    public AjaxResult unreadCount() {
        String username = SecurityUtils.getUsername();
        return AjaxResult.success(ccRecordService.getUnreadCount(username));
    }

    @PutMapping("/read/{id}")
    public AjaxResult markAsRead(@PathVariable Long id) {
        String username = SecurityUtils.getUsername();
        return AjaxResult.success(ccRecordService.markAsRead(id, username));
    }

    @PutMapping("/readAll")
    public AjaxResult markAllAsRead() {
        String username = SecurityUtils.getUsername();
        ccRecordService.markAllAsRead(username);
        return AjaxResult.success();
    }
}
