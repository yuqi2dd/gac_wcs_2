package com.worldline.wcs.base.jpa.operate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "CT_CASE_OPERATE_LINK")
public class CaseOperateLink {

    @Id
    @Column(name = "ID", length = 32)
    private String id;

    @Column(name = "CASE_TYPE_ID", length = 10)
    private String caseTypeId;

    @Column(name = "OPERATE_CODE", length = 10)
    private String operateCode;

    @Column(name = "position_id", length = 10)
    private String position;

    @Column(name = "type", length = 1)
    private String type;

    @Column(name = "task_Category_Id", length = 10)
    private String taskCategoryId;

    @Column(name = "IS_SME", length = 1)
    private String isSME;

    @Column(name = "OPERATE_ORDER")
    private Integer operateOrder;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCaseTypeId() {
        return caseTypeId;
    }

    public void setCaseTypeId(String caseTypeId) {
        this.caseTypeId = caseTypeId;
    }

    public String getOperateCode() {
        return operateCode;
    }

    public void setOperateCode(String operateCode) {
        this.operateCode = operateCode;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getTaskCategoryId() {
        return taskCategoryId;
    }

    public void setTaskCategoryId(String taskCategoryId) {
        this.taskCategoryId = taskCategoryId;
    }

    public String getIsSME() {
        return isSME;
    }

    public void setIsSME(String isSME) {
        this.isSME = isSME;
    }

    public Integer getOperateOrder() {
        return operateOrder;
    }

    public void setOperateOrder(Integer operateOrder) {
        this.operateOrder = operateOrder;
    }
}
