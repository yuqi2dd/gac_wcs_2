package com.worldline.wcs.base.jpa.legacyframe;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "CM_TASK_TYPE")
public class TaskType {

    @Id
    @Column(name = "TASK_TYPE_ID", length = 10)
    private String taskTypeId;

    @Column(name = "CATEGORY_ID", nullable = false, length = 4)
    private String categoryId;

    @Column(name = "TASK_TYPE_NAME", nullable = false, length = 60)
    private String taskTypeName;

    @Column(name = "TASK_TYPE_NAME_EN", nullable = true, length = 60)
    private String taskTypeNameEn;

    @Column(name = "TASK_TYPE_DESCRIPTION", length = 90)
    private String taskTypeDescription;

    @Column(name = "TASK_TYPE_DESCRIPTION_EN", length = 90)
    private String taskTypeDescriptionEn;

    @Column(name = "TASK_TYPE_ASSIGN_METHOD", length = 10)
    private String taskTypeAssignMethod;

    @Column(name = "AUTOTRANS_FLAG", nullable = false, length = 1)
    private String autotransFlag;

    @Column(name = "DISPLAY_ORDER")
    private Integer displayOrder;

    @Column(name = "BALANCE_STRATEGY", nullable = false)
    private String balanceStrategy;

    @Column(name = "IS_ALLOW_TRANSIN_MANUAL")
    private String isAllowTransInManual;

    @Column(name = "IS_ALLOW_TRANSOut_MANUAL")
    private String isAllowTransOutManual;

    @Column(name = "TASK_TYPE_CODE", length = 2)
    private String taskTypeCode;

    @Column(name = "RISK_LEVEL")
    private Integer riskLevel;

    @Column(name = "HAND3")
    private Integer hand3;

    @Column(name = "ACTION_CODE_SCHEMA_ID", nullable = false, length = 10)
    private String schema;

    @Column(name = "SORT_TEMPLATE_ID", length = 8)
    private String contentTemplate;

    public String getTaskTypeId() {
        return taskTypeId;
    }

    public void setTaskTypeId(String taskTypeId) {
        this.taskTypeId = taskTypeId;
    }

    public String getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(String categoryId) {
        this.categoryId = categoryId;
    }

    public String getTaskTypeName() {
        return taskTypeName;
    }

    public void setTaskTypeName(String taskTypeName) {
        this.taskTypeName = taskTypeName;
    }

    public String getTaskTypeNameEn() {
        return taskTypeNameEn;
    }

    public void setTaskTypeNameEn(String taskTypeNameEn) {
        this.taskTypeNameEn = taskTypeNameEn;
    }

    public String getTaskTypeDescription() {
        return taskTypeDescription;
    }

    public void setTaskTypeDescription(String taskTypeDescription) {
        this.taskTypeDescription = taskTypeDescription;
    }

    public String getTaskTypeDescriptionEn() {
        return taskTypeDescriptionEn;
    }

    public void setTaskTypeDescriptionEn(String taskTypeDescriptionEn) {
        this.taskTypeDescriptionEn = taskTypeDescriptionEn;
    }

    public String getTaskTypeAssignMethod() {
        return taskTypeAssignMethod;
    }

    public void setTaskTypeAssignMethod(String taskTypeAssignMethod) {
        this.taskTypeAssignMethod = taskTypeAssignMethod;
    }

    public String getAutotransFlag() {
        return autotransFlag;
    }

    public void setAutotransFlag(String autotransFlag) {
        this.autotransFlag = autotransFlag;
    }

    public Integer getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }

    public String getBalanceStrategy() {
        return balanceStrategy;
    }

    public void setBalanceStrategy(String balanceStrategy) {
        this.balanceStrategy = balanceStrategy;
    }

    public String getIsAllowTransInManual() {
        return isAllowTransInManual;
    }

    public void setIsAllowTransInManual(String isAllowTransInManual) {
        this.isAllowTransInManual = isAllowTransInManual;
    }

    public String getIsAllowTransOutManual() {
        return isAllowTransOutManual;
    }

    public void setIsAllowTransOutManual(String isAllowTransOutManual) {
        this.isAllowTransOutManual = isAllowTransOutManual;
    }

    public String getTaskTypeCode() {
        return taskTypeCode;
    }

    public void setTaskTypeCode(String taskTypeCode) {
        this.taskTypeCode = taskTypeCode;
    }

    public Integer getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(Integer riskLevel) {
        this.riskLevel = riskLevel;
    }

    public Integer getHand3() {
        return hand3;
    }

    public void setHand3(Integer hand3) {
        this.hand3 = hand3;
    }

    public String getSchema() {
        return schema;
    }

    public void setSchema(String schema) {
        this.schema = schema;
    }

    public String getContentTemplate() {
        return contentTemplate;
    }

    public void setContentTemplate(String contentTemplate) {
        this.contentTemplate = contentTemplate;
    }
}
