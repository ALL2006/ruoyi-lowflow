package com.ruoyi.activiti.domain;

import java.util.Date;

public class WfFormVersion {
    private Long id;
    private Long designId;
    private Integer version;
    private String formJson;
    private String processJson;
    private String createdBy;
    private Date createdTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getDesignId() { return designId; }
    public void setDesignId(Long designId) { this.designId = designId; }
    public Integer getVersion() { return version; }
    public void setVersion(Integer version) { this.version = version; }
    public String getFormJson() { return formJson; }
    public void setFormJson(String formJson) { this.formJson = formJson; }
    public String getProcessJson() { return processJson; }
    public void setProcessJson(String processJson) { this.processJson = processJson; }
    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
    public Date getCreatedTime() { return createdTime; }
    public void setCreatedTime(Date createdTime) { this.createdTime = createdTime; }
}
