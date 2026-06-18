package com.worldline.wcs.base.jpa.legacyframe;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

@Entity
@IdClass(ActionSchemaId.class)
@Table(name = "CM_ACTION_SCHEMA")
public class ActionSchema {

    @Id
    @Column(name = "ACTION_CODE_ID", length = 8)
    private String actionCodeId;

    @Id
    @Column(name = "SCHEMA_ID", length = 10)
    private String schemaId;

    @Column(name = "SCHEMA_ID", nullable = false, length = 10)
    private String schema;

    public String getActionCodeId() {
        return actionCodeId;
    }

    public void setActionCodeId(String actionCodeId) {
        this.actionCodeId = actionCodeId;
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
}
