package com.ruoyi.activiti.service.impl;

import com.ruoyi.activiti.domain.SysNotification;
import com.ruoyi.activiti.mapper.SysNotificationMapper;
import com.ruoyi.activiti.service.ISysNotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SysNotificationServiceImpl implements ISysNotificationService {

    @Autowired
    private SysNotificationMapper notificationMapper;

    @Override
    public void sendNotification(Long userId, String title, String content, String type, String relatedId) {
        SysNotification notification = new SysNotification();
        notification.setUserId(userId);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setType(type);
        notification.setRelatedId(relatedId);
        notificationMapper.insertNotification(notification);
    }

    @Override
    public List<SysNotification> getUnreadNotifications(Long userId) {
        return notificationMapper.selectUnreadByUserId(userId);
    }

    @Override
    public int getUnreadCount(Long userId) {
        return notificationMapper.selectUnreadCountByUserId(userId);
    }

    @Override
    public boolean markAsRead(Long id, Long userId) {
        return notificationMapper.markAsRead(id, userId) > 0;
    }

    @Override
    public void markAllAsRead(Long userId) {
        notificationMapper.markAllAsRead(userId);
    }

    @Override
    public List<SysNotification> getAllNotifications(Long userId) {
        return notificationMapper.selectByUserId(userId);
    }
}
