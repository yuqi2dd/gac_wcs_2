package com.worldline.wcs.base.jpa.legacyframe;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

@Entity
@IdClass(TmplExptAuthId.class)
@Table(name = "SM_TMPL_EXPT_AUTH")
public class TmplExptAuth {

    @Id
    @Column(name = "CONTENT_TEMPLATE_ID")
    private String contentTemplateID;

    @Id
    @Column(name = "ROLE_ID")
    private String roleID;

    @Column(name = "EXPORT", nullable = false)
    private String export;

    @Column(name = "CONTENT_TEMPLATE_ID", nullable = false)
    private String contentTemplate;

    @Column(name = "ROLE_ID", nullable = false)
    private String role;

    public String getContentTemplateID() {
        return contentTemplateID;
    }

    public void setContentTemplateID(String contentTemplateID) {
        this.contentTemplateID = contentTemplateID;
    }

    public String getRoleID() {
        return roleID;
    }

    public void setRoleID(String roleID) {
        this.roleID = roleID;
    }

    public String getExport() {
        return export;
    }

    public void setExport(String export) {
        this.export = export;
    }

    public String getContentTemplate() {
        return contentTemplate;
    }

    public void setContentTemplate(String contentTemplate) {
        this.contentTemplate = contentTemplate;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
