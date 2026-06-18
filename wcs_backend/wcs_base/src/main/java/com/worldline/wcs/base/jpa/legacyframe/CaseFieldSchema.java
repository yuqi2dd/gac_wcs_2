package com.worldline.wcs.base.jpa.legacyframe;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

@Entity
@IdClass(CaseFieldSchemaId.class)
@Table(name = "CM_CASE_FIELD_SCHEMA")
public class CaseFieldSchema {

    @Id
    @Column(name = "FIELD_ITEM_ID", length = 10)
    private String fieldItemId;

    @Id
    @Column(name = "SCHEMA_ID", length = 10)
    private String schemaId;

    @Column(name = "SCHEMA_ID", nullable = false, length = 10)
    private String schema;

    @Column(name = "FIELD_ITEM_ID", nullable = false, length = 10)
    private String caseField;

    public String getFieldItemId() {
        return fieldItemId;
    }

    public void setFieldItemId(String fieldItemId) {
        this.fieldItemId = fieldItemId;
    }

    public String getSchemaId() {
        return schemaId;
    }

    public void setSchemaId(String schemaId) {
        this.schemaId = schemaId;
    }

    public String getSchema() {
        return schema;
    }

    public void setSchema(String schema) {
        this.schema = schema;
    }

    public String getCaseField() {
        return caseField;
    }

    public void setCaseField(String caseField) {
        this.caseField = caseField;
    }
}
