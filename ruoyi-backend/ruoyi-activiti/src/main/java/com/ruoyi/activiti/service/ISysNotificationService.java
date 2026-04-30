package com.ruoyi.activiti.service;

import com.ruoyi.activiti.domain.SysNotification;
import java.util.List;

public interface ISysNotificationService {

    void sendNotification(Long userId, String title, String content, String type, String relatedId);

    List<SysNotification> getUnreadNotifications(Long userId);

    int getUnreadCount(Long userId);

    boolean markAsRead(Long id, Long userId);

    void markAllAsRead(Long userId);

    List<SysNotification> getAllNotifications(Long userId);
}
