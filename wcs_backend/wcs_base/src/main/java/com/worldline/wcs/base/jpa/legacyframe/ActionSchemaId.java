package com.worldline.wcs.base.jpa.legacyframe;

import java.io.Serializable;
import java.util.Objects;

public class ActionSchemaId implements Serializable {

    private String actionCodeId;
    private String schemaId;

    public ActionSchemaId() {
    }
    public String getActionCodeId() {        return actionCodeId;    }    public void setActionCodeId(String actionCodeId) {        this.actionCodeId = actionCodeId;    }    public String getSchemaId() {        return schemaId;    }    public void setSchemaId(String schemaId) {        this.schemaId = schemaId;    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ActionSchemaId that)) {
            return false;
        }
        return Objects.equals(actionCodeId, that.actionCodeId) && Objects.equals(schemaId, that.schemaId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(actionCodeId, schemaId);
    }
}
