package com.worldline.wcs.web.bizparameters.operationlink.dto;

public class OperationLinkAddRequest {

    private String type;
    private String isSme;
    private String operateCode;
    private String caseTypeId;
    private String taskCategoryId;
    private String position;
    private Integer buttonOrder;

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getIsSme() {
        return isSme;
    }

    public void setIsSme(String isSme) {
        this.isSme = isSme;
    }

    public String getOperateCode() {
        return operateCode;
    }

    public void setOperateCode(String operateCode) {
        this.operateCode = operateCode;
    }

    public String getCaseTypeId() {
        return caseTypeId;
    }

    public void setCaseTypeId(String caseTypeId) {
        this.caseTypeId = caseTypeId;
    }

    public String getTaskCategoryId() {
        return taskCategoryId;
    }

    public void setTaskCategoryId(String taskCategoryId) {
        this.taskCategoryId = taskCategoryId;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public Integer getButtonOrder() {
        return buttonOrder;
    }

    public void setButtonOrder(Integer buttonOrder) {
        this.buttonOrder = buttonOrder;
    }
}
