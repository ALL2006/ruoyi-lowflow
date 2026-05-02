package com.ruoyi.activiti.service.impl;

import com.ruoyi.activiti.domain.ActCcRecord;
import com.ruoyi.activiti.mapper.ActCcRecordMapper;
import com.ruoyi.activiti.service.IActCcRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ActCcRecordServiceImpl implements IActCcRecordService {

    @Autowired
    private ActCcRecordMapper ccRecordMapper;

    @Override
    public void insertCcRecord(ActCcRecord record) {
        ccRecordMapper.insertCcRecord(record);
    }

    @Override
    public List<ActCcRecord> getCcRecordsByReceiver(String receiverId) {
        return ccRecordMapper.selectByReceiverId(receiverId);
    }

    @Override
    public int getUnreadCount(String receiverId) {
        return ccRecordMapper.selectUnreadCountByReceiverId(receiverId);
    }

    @Override
    public boolean markAsRead(Long id, String receiverId) {
        return ccRecordMapper.markAsRead(id, receiverId) > 0;
    }

    @Override
    public void markAllAsRead(String receiverId) {
        ccRecordMapper.markAllAsRead(receiverId);
    }
}
