package com.worldline.wcs.base.jpa.legacyframe;

import java.io.Serializable;
import java.util.Objects;

public class CaseFieldSchemaId implements Serializable {

    private String fieldItemId;
    private String schemaId;

    public CaseFieldSchemaId() {
    }
    public String getFieldItemId() {        return fieldItemId;    }    public void setFieldItemId(String fieldItemId) {        this.fieldItemId = fieldItemId;    }    public String getSchemaId() {        return schemaId;    }    public void setSchemaId(String schemaId) {        this.schemaId = schemaId;    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CaseFieldSchemaId that)) {
            return false;
        }
        return Objects.equals(fieldItemId, that.fieldItemId) && Objects.equals(schemaId, that.schemaId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(fieldItemId, schemaId);
    }
}
