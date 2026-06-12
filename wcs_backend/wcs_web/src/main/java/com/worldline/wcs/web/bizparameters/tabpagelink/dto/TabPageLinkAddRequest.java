package com.worldline.wcs.web.bizparameters.tabpagelink.dto;

public class TabPageLinkAddRequest {

    private String type;
    private String tabPageCode;
    private String caseTypeId;
    private String taskCategoryId;
    private String position;
    private String isSme;
    private Integer pageOrder;

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getTabPageCode() {
        return tabPageCode;
    }

    public void setTabPageCode(String tabPageCode) {
        this.tabPageCode = tabPageCode;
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

    public String getIsSme() {
        return isSme;
    }

    public void setIsSme(String isSme) {
        this.isSme = isSme;
    }

    public Integer getPageOrder() {
        return pageOrder;
    }

    public void setPageOrder(Integer pageOrder) {
        this.pageOrder = pageOrder;
    }
}
