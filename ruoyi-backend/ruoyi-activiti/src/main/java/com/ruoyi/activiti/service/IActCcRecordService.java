package com.ruoyi.activiti.service;

import com.ruoyi.activiti.domain.ActCcRecord;
import java.util.List;

public interface IActCcRecordService {

    void insertCcRecord(ActCcRecord record);

    List<ActCcRecord> getCcRecordsByReceiver(String receiverId);

    int getUnreadCount(String receiverId);

    boolean markAsRead(Long id, String receiverId);

    void markAllAsRead(String receiverId);
}
