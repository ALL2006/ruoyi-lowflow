package com.ruoyi.activiti.domain.dto;

import java.util.List;

public class TaskApprovalDTO {

    private String comment;
    private String action;
    private List<ActWorkflowFormDataDTO> formData;

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public List<ActWorkflowFormDataDTO> getFormData() {
        return formData;
    }

    public void setFormData(List<ActWorkflowFormDataDTO> formData) {
        this.formData = formData;
    }
}
