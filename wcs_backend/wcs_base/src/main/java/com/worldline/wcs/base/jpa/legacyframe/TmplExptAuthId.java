package com.worldline.wcs.base.jpa.legacyframe;

import java.io.Serializable;
import java.util.Objects;

public class TmplExptAuthId implements Serializable {

    private String contentTemplateID;
    private String roleID;

    public TmplExptAuthId() {
    }
    public String getContentTemplateID() {        return contentTemplateID;    }    public void setContentTemplateID(String contentTemplateID) {        this.contentTemplateID = contentTemplateID;    }    public String getRoleID() {        return roleID;    }    public void setRoleID(String roleID) {        this.roleID = roleID;    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TmplExptAuthId that)) {
            return false;
        }
        return Objects.equals(contentTemplateID, that.contentTemplateID) && Objects.equals(roleID, that.roleID);
    }

    @Override
    public int hashCode() {
        return Objects.hash(contentTemplateID, roleID);
    }
}
