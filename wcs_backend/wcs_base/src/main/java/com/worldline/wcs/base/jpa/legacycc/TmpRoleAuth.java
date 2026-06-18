package com.worldline.wcs.base.jpa.legacycc;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "TMP_ROLE_AUTH")
public class TmpRoleAuth {

    @Id
    @Column(name = "ID", length = 20)
    private String id;

    @Column(name = "ROLE_ID", nullable = false)
    private String roleId;

    @Column(name = "TEMPLATE_ID", nullable = false)
    private String contentTemplateId;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getRoleId() {
        return roleId;
    }

    public void setRoleId(String roleId) {
        this.roleId = roleId;
    }

    public String getContentTemplateId() {
        return contentTemplateId;
    }

    public void setContentTemplateId(String contentTemplateId) {
        this.contentTemplateId = contentTemplateId;
    }

}
