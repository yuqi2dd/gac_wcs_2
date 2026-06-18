package com.worldline.wcs.base.jpa.operationlink.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * 鍔熻兘鎸夐挳瀹氫箟锛屾彁渚涢厤缃〉涓嬫媺鍜屽垪琛ㄥ睍绀哄悕绉般€?
 */
@Entity
@Table(name = "CT_CASE_OPERATE")
public class OperationDefinition {

    @Id
    @Column(name = "OPERATE_CODE", nullable = false)
    private String operateCode;

    @Column(name = "OPERATE_NAME")
    private String operateName;

    @Column(name = "OPERATE_NAME_EN")
    private String operateNameEn;

    public String getOperateCode() {
        return operateCode;
    }

    public void setOperateCode(String operateCode) {
        this.operateCode = operateCode;
    }

    public String getOperateName() {
        return operateName;
    }

    public void setOperateName(String operateName) {
        this.operateName = operateName;
    }

    public String getOperateNameEn() {
        return operateNameEn;
    }

    public void setOperateNameEn(String operateNameEn) {
        this.operateNameEn = operateNameEn;
    }
}
