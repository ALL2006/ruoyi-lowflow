package com.ruoyi.activiti.domain;

import com.ruoyi.common.core.domain.BaseEntity;

public class ActFlowDesign extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String code;
    private String name;
    private String processJson;
    private Integer enable;
    private Integer version;
    private Integer sort;
    private String groupId;
    private String icon;
    private Integer delFlag;

    // Tab① 基础设置扩展
    private String iconColor;
    private String admins;

    // Tab② 表单设计
    private String formJson;

    // Tab④ 高级设置
    private Integer withdrawEnabled;
    private Integer withdrawDays;
    private Integer titleType;
    private String titleExpression;
    private Integer printEnabled;
    private Integer duplicateHandler;
    private Integer isTemplate;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getProcessJson() {
        return processJson;
    }

    public void setProcessJson(String processJson) {
        this.processJson = processJson;
    }

    public Integer getEnable() {
        return enable;
    }

    public void setEnable(Integer enable) {
        this.enable = enable;
    }

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    public Integer getSort() {
        return sort;
    }

    public void setSort(Integer sort) {
        this.sort = sort;
    }

    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public Integer getDelFlag() {
        return delFlag;
    }

    public void setDelFlag(Integer delFlag) {
        this.delFlag = delFlag;
    }

    public String getIconColor() {
        return iconColor;
    }

    public void setIconColor(String iconColor) {
        this.iconColor = iconColor;
    }

    public String getAdmins() {
        return admins;
    }

    public void setAdmins(String admins) {
        this.admins = admins;
    }

    public String getFormJson() {
        return formJson;
    }

    public void setFormJson(String formJson) {
        this.formJson = formJson;
    }

    public Integer getWithdrawEnabled() {
        return withdrawEnabled;
    }

    public void setWithdrawEnabled(Integer withdrawEnabled) {
        this.withdrawEnabled = withdrawEnabled;
    }

    public Integer getWithdrawDays() {
        return withdrawDays;
    }

    public void setWithdrawDays(Integer withdrawDays) {
        this.withdrawDays = withdrawDays;
    }

    public Integer getTitleType() {
        return titleType;
    }

    public void setTitleType(Integer titleType) {
        this.titleType = titleType;
    }

    public String getTitleExpression() {
        return titleExpression;
    }

    public void setTitleExpression(String titleExpression) {
        this.titleExpression = titleExpression;
    }

    public Integer getPrintEnabled() {
        return printEnabled;
    }

    public void setPrintEnabled(Integer printEnabled) {
        this.printEnabled = printEnabled;
    }

    public Integer getDuplicateHandler() {
        return duplicateHandler;
    }

    public void setDuplicateHandler(Integer duplicateHandler) {
        this.duplicateHandler = duplicateHandler;
    }

    public Integer getIsTemplate() {
        return isTemplate;
    }

    public void setIsTemplate(Integer isTemplate) {
        this.isTemplate = isTemplate;
    }
}
