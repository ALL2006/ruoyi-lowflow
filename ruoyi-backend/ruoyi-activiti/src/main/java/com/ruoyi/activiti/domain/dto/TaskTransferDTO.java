package com.ruoyi.activiti.domain.dto;

public class TaskTransferDTO {

    private String targetUserId;
    private String comment;

    public String getTargetUserId() { return targetUserId; }
    public void setTargetUserId(String targetUserId) { this.targetUserId = targetUserId; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
}
