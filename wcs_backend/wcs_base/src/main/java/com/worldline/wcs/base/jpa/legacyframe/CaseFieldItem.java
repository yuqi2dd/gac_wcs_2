package com.worldline.wcs.base.jpa.legacyframe;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "CM_CASE_FIELD_ITEM")
public class CaseFieldItem {

    @Id
    @Column(name = "FIELD_ITEM_ID", length = 10)
    private String fieldItemId;

    @Column(name = "FIELD_NAME", nullable = false, length = 60)
    private String fieldName;

    @Column(name = "FIELD_DESC", length = 90)
    private String fieldDesc;

    @Column(name = "FIELD_TYPE", nullable = false, length = 10)
    private String fieldType;

    @Column(name = "AGENT_FIELD", length = 1)
    private String agentField;

    public String getFieldItemId() {
        return fieldItemId;
    }

    public void setFieldItemId(String fieldItemId) {
        this.fieldItemId = fieldItemId;
    }

    public String getFieldName() {
        return fieldName;
    }

    public void setFieldName(String fieldName) {
        this.fieldName = fieldName;
    }

    public String getFieldDesc() {
        return fieldDesc;
    }

    public void setFieldDesc(String fieldDesc) {
        this.fieldDesc = fieldDesc;
    }

    public String getFieldType() {
        return fieldType;
    }

    public void setFieldType(String fieldType) {
        this.fieldType = fieldType;
    }

    public String getAgentField() {
        return agentField;
    }

    public void setAgentField(String agentField) {
        this.agentField = agentField;
    }
}
