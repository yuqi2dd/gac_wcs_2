package com.worldline.wcs.web.bizparameters.tabpagelink.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "CT_TAB_PAGE_LINK")
public class TabPageLink {

    @Id
    @Column(name = "ID")
    private String id;

    @Column(name = "CASE_TYPE_ID")
    private String caseTypeId;

    @Column(name = "TAB_PAGE_CODE")
    private String tabPageCode;

    @Column(name = "POSITION_ID")
    private String positionId;

    @Column(name = "TYPE")
    private String type;

    @Column(name = "TASK_CATEGORY_ID")
    private String taskCategoryId;

    @Column(name = "IS_SME")
    private String isSme;

    @Column(name = "PAGE_ORDER")
    private Integer pageOrder;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getCaseTypeId() { return caseTypeId; }
    public void setCaseTypeId(String caseTypeId) { this.caseTypeId = caseTypeId; }
    public String getTabPageCode() { return tabPageCode; }
    public void setTabPageCode(String tabPageCode) { this.tabPageCode = tabPageCode; }
    public String getPositionId() { return positionId; }
    public void setPositionId(String positionId) { this.positionId = positionId; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getTaskCategoryId() { return taskCategoryId; }
    public void setTaskCategoryId(String taskCategoryId) { this.taskCategoryId = taskCategoryId; }
    public String getIsSme() { return isSme; }
    public void setIsSme(String isSme) { this.isSme = isSme; }
    public Integer getPageOrder() { return pageOrder; }
    public void setPageOrder(Integer pageOrder) { this.pageOrder = pageOrder; }
}
