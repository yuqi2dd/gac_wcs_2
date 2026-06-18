package com.worldline.wcs.base.jpa.legacyframe;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "CT_SCHEMA_TYPE")
public class SchemaType {

    @Id
    @Column(name = "SCHEMA_TYPE_ID", length = 3)
    private String schemaTypeId;

    @Column(name = "SCHEMA_TYPE_DESC", length = 90)
    private String schemaTypeDesc;

    @Column(name = "ISVALID", nullable = false, length = 1)
    private String isvalid;

    public String getSchemaTypeId() {
        return schemaTypeId;
    }

    public void setSchemaTypeId(String schemaTypeId) {
        this.schemaTypeId = schemaTypeId;
    }

    public String getSchemaTypeDesc() {
        return schemaTypeDesc;
    }

    public void setSchemaTypeDesc(String schemaTypeDesc) {
        this.schemaTypeDesc = schemaTypeDesc;
    }

    public String getIsvalid() {
        return isvalid;
    }

    public void setIsvalid(String isvalid) {
        this.isvalid = isvalid;
    }
}
