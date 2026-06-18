package com.worldline.wcs.base.jpa.operationlink.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * 鍔熻兘鎸夐挳閰嶇疆鍏崇郴锛屾帶鍒朵笉鍚岀被鍨嬨€侀樁娈点€佷换鍔￠槦鍒楀拰宀椾綅涓嬬殑鎸夐挳灞曠ず銆?
 */
@Entity
@Table(name = "CT_CASE_OPERATE_LINK")
public class OperationLink {

    @Id
    @Column(name = "ID", nullable = false)
    private String id;

    @Column(name = "TYPE")
    private String type;

    @Column(name = "IS_SME")
    private String isSme;

    @Column(name = "OPERATE_CODE")
    private String operateCode;

    @Column(name = "CASE_TYPE_ID")
    private String caseTypeId;

    @Column(name = "TASK_CATEGORY_ID")
    private String taskCategoryId;

    @Column(name = "POSITION_ID")
    private String position;

    @Column(name = "OPERATE_ORDER")
    private Integer buttonOrder;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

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
