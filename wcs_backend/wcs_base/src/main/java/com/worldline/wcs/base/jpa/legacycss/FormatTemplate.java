package com.worldline.wcs.base.jpa.legacycss;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "TM_FORMAT_TEMPLATE")
public class FormatTemplate {

    @Id
    @Column(name = "TEMPLATE_CODE", length = 8)
    private String templateCode;

    @Column(name = "TEMPLATE_NAME", nullable = false, length = 50)
    private String templateName;

    @Column(name = "TEMPLATE_TYPE", nullable = false, length = 4)
    private String templateType;

    @Column(name = "TEMPLATE_PATH", nullable = false)
    private String templatePath;

    @Column(name = "UPDATE_USER_ID", nullable = false)
    private String updateUserId;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "UPDATE_DT", nullable = false)
    private Date updateDt;

    @Column(name = "DEFAULT_TARGET_ROLE_DSC", length = 50)
    private String defaultTargetRoleDsc;

    @Column(name = "DEFAULT_TARGET_ROLE_CDE", length = 5)
    private String defaultTargetRoleCde;

    public String getTemplateCode() {
        return templateCode;
    }

    public void setTemplateCode(String templateCode) {
        this.templateCode = templateCode;
    }

    public String getTemplateName() {
        return templateName;
    }

    public void setTemplateName(String templateName) {
        this.templateName = templateName;
    }

    public String getTemplateType() {
        return templateType;
    }

    public void setTemplateType(String templateType) {
        this.templateType = templateType;
    }

    public String getTemplatePath() {
        return templatePath;
    }

    public void setTemplatePath(String templatePath) {
        this.templatePath = templatePath;
    }

    public String getUpdateUserId() {
        return updateUserId;
    }

    public void setUpdateUserId(String updateUserId) {
        this.updateUserId = updateUserId;
    }

    public Date getUpdateDt() {
        return updateDt;
    }

    public void setUpdateDt(Date updateDt) {
        this.updateDt = updateDt;
    }

    public String getDefaultTargetRoleDsc() {
        return defaultTargetRoleDsc;
    }

    public void setDefaultTargetRoleDsc(String defaultTargetRoleDsc) {
        this.defaultTargetRoleDsc = defaultTargetRoleDsc;
    }

    public String getDefaultTargetRoleCde() {
        return defaultTargetRoleCde;
    }

    public void setDefaultTargetRoleCde(String defaultTargetRoleCde) {
        this.defaultTargetRoleCde = defaultTargetRoleCde;
    }
}
