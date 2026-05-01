package com.ruoyi.activiti.domain;

public class WfNodeFieldPermission {
    private Long id;
    private Long designId;
    private String nodeId;
    private String fieldKey;
    private Integer permission; // 1=editable, 2=readonly, 3=hidden

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getDesignId() { return designId; }
    public void setDesignId(Long designId) { this.designId = designId; }
    public String getNodeId() { return nodeId; }
    public void setNodeId(String nodeId) { this.nodeId = nodeId; }
    public String getFieldKey() { return fieldKey; }
    public void setFieldKey(String fieldKey) { this.fieldKey = fieldKey; }
    public Integer getPermission() { return permission; }
    public void setPermission(Integer permission) { this.permission = permission; }
}
