package com.worldline.wcs.base.jpa.legacyframe;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "CM_SCHEMA")
public class Schema {

    @Id
    @Column(name = "SCHEMA_ID", length = 10)
    private String schemaId;

    @Column(name = "SCHEMA_DESC", length = 90)
    private String schemaDesc;

    @Column(name = "SCHEMA_TYPE_ID", nullable = false, length = 3)
    private String schemaTypeId;

    @Column(name = "CASE_TYPE_ID", nullable = false, length = 4)
    private String caseTypeId;

    @Column(name = "ORG_ID", nullable = false, length = 10)
    private String org;

    public String getSchemaId() {
        return schemaId;
    }

    public void setSchemaId(String schemaId) {
        this.schemaId = schemaId;
    }

    public String getSchemaDesc() {
        return schemaDesc;
    }

    public void setSchemaDesc(String schemaDesc) {
        this.schemaDesc = schemaDesc;
    }

    public String getSchemaTypeId() {
        return schemaTypeId;
    }

    public void setSchemaTypeId(String schemaTypeId) {
        this.schemaTypeId = schemaTypeId;
    }

    public String getCaseTypeId() {
        return caseTypeId;
    }

    public void setCaseTypeId(String caseTypeId) {
        this.caseTypeId = caseTypeId;
    }

    public String getOrg() {
        return org;
    }

    public void setOrg(String org) {
        this.org = org;
    }
}
