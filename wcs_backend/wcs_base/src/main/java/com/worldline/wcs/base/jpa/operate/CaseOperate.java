package com.worldline.wcs.base.jpa.operate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "CT_CASE_OPERATE")
public class CaseOperate {

    @Id
    @Column(name = "OPERATE_CODE", length = 10)
    private String operateCode;

    @Column(name = "OPERATE_NAME", nullable = false, length = 20)
    private String operateName;

    @Column(name = "OPERATE_NAME_EN", nullable = false, length = 20)
    private String operateNameEn;

    @Column(name = "OPERATE_SCRIPT", length = 100)
    private String operateScript;

    @Column(name = "BUTTON_ICON")
    private String buttonIcon;

    @Column(name = "DISPLAY_FLAG", length = 1)
    private String displayFlag;

    public String getOperateCode() {
        return operateCode;
    }

    public void setOperateCode(String operateCode) {
        this.operateCode = operateCode;
    }

    public String getOperateName() {
        return operateName;
    }

    public void setOperateName(String operateName) {
        this.operateName = operateName;
    }

    public String getOperateNameEn() {
        return operateNameEn;
    }

    public void setOperateNameEn(String operateNameEn) {
        this.operateNameEn = operateNameEn;
    }

    public String getOperateScript() {
        return operateScript;
    }

    public void setOperateScript(String operateScript) {
        this.operateScript = operateScript;
    }

    public String getButtonIcon() {
        return buttonIcon;
    }

    public void setButtonIcon(String buttonIcon) {
        this.buttonIcon = buttonIcon;
    }

    public String getDisplayFlag() {
        return displayFlag;
    }

    public void setDisplayFlag(String displayFlag) {
        this.displayFlag = displayFlag;
    }
}
