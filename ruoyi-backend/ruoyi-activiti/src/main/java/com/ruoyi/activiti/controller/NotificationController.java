package com.ruoyi.activiti.controller;

import com.ruoyi.activiti.domain.SysNotification;
import com.ruoyi.activiti.service.ISysNotificationService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/notification")
public class NotificationController extends BaseController {

    @Autowired
    private ISysNotificationService notificationService;

    @GetMapping("/unread")
    public AjaxResult getUnread() {
        Long userId = SecurityUtils.getLoginUser().getUser().getUserId();
        List<SysNotification> list = notificationService.getUnreadNotifications(userId);
        return AjaxResult.success(list);
    }

    @GetMapping("/unreadCount")
    public AjaxResult getUnreadCount() {
        Long userId = SecurityUtils.getLoginUser().getUser().getUserId();
        return AjaxResult.success(notificationService.getUnreadCount(userId));
    }

    @GetMapping("/list")
    public AjaxResult getAll() {
        Long userId = SecurityUtils.getLoginUser().getUser().getUserId();
        List<SysNotification> list = notificationService.getAllNotifications(userId);
        return AjaxResult.success(list);
    }

    @PutMapping("/read/{id}")
    public AjaxResult markAsRead(@PathVariable Long id) {
        Long userId = SecurityUtils.getLoginUser().getUser().getUserId();
        return AjaxResult.success(notificationService.markAsRead(id, userId));
    }

    @PutMapping("/readAll")
    public AjaxResult markAllAsRead() {
        Long userId = SecurityUtils.getLoginUser().getUser().getUserId();
        notificationService.markAllAsRead(userId);
        return AjaxResult.success();
    }
}
