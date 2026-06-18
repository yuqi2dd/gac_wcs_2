package com.worldline.wcs.base.jpa.legacyframe;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "CM_CASE_FIELD")
public class CaseField {

    @Id
    @Column(name = "FIELD_ENTITY_ID", length = 20)
    private String fieldEntityId;

    @Column(name = "FIELD_NAME", nullable = false, length = 60)
    private String fieldName;

    @Column(name = "FIELD_VALUE", length = 100)
    private String fieldValue;

    @Column(name = "FIELD_DESC", length = 90)
    private String fieldDesc;

    @Column(name = "CASE_ID", nullable = false, length = 20)
    private String myCase;

    public String getFieldEntityId() {
        return fieldEntityId;
    }

    public void setFieldEntityId(String fieldEntityId) {
        this.fieldEntityId = fieldEntityId;
    }

    public String getFieldName() {
        return fieldName;
    }

    public void setFieldName(String fieldName) {
        this.fieldName = fieldName;
    }

    public String getFieldValue() {
        return fieldValue;
    }

    public void setFieldValue(String fieldValue) {
        this.fieldValue = fieldValue;
    }

    public String getFieldDesc() {
        return fieldDesc;
    }

    public void setFieldDesc(String fieldDesc) {
        this.fieldDesc = fieldDesc;
    }

    public String getMyCase() {
        return myCase;
    }

    public void setMyCase(String myCase) {
        this.myCase = myCase;
    }
}
