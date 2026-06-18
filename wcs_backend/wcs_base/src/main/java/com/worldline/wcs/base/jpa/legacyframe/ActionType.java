package com.worldline.wcs.base.jpa.legacyframe;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "CT_ACTION_TYPE")
public class ActionType {

    @Id
    @Column(name = "ACTION_TYPE_ID", length = 8)
    private String actionTypeId;

    @Column(name = "ACTION_TYPE_NAME", nullable = false, length = 60)
    private String actionTypeName;

    @Column(name = "ACTION_TYPE_NAME_EN", length = 60)
    private String actionTypeNameEn;

    @Column(name = "ACTION_TYPE_DESC", length = 90)
    private String actionTypeDesc;

    @Column(name = "ACTION_TYPE_DESC_EN", length = 90)
    private String actionTypeDescEn;

    @Column(name = "ACTION_SCREEN", length = 50)
    private String actionScreen;

    @Column(name = "PERFORMANCE_ID", nullable = false, length = 8)
    private String performanceId;

    @Column(name = "ISVALID", nullable = false, length = 1)
    private String isvalid;

    @Column(name = "ML_ID", length = 3)
    private String mlId;

    public String getActionTypeId() {
        return actionTypeId;
    }

    public void setActionTypeId(String actionTypeId) {
        this.actionTypeId = actionTypeId;
    }

    public String getActionTypeName() {
        return actionTypeName;
    }

    public void setActionTypeName(String actionTypeName) {
        this.actionTypeName = actionTypeName;
    }

    public String getActionTypeNameEn() {
        return actionTypeNameEn;
    }

    public void setActionTypeNameEn(String actionTypeNameEn) {
        this.actionTypeNameEn = actionTypeNameEn;
    }

    public String getActionTypeDesc() {
        return actionTypeDesc;
    }

    public void setActionTypeDesc(String actionTypeDesc) {
        this.actionTypeDesc = actionTypeDesc;
    }

    public String getActionTypeDescEn() {
        return actionTypeDescEn;
    }

    public void setActionTypeDescEn(String actionTypeDescEn) {
        this.actionTypeDescEn = actionTypeDescEn;
    }

    public String getActionScreen() {
        return actionScreen;
    }

    public void setActionScreen(String actionScreen) {
        this.actionScreen = actionScreen;
    }

    public String getPerformanceId() {
        return performanceId;
    }

    public void setPerformanceId(String performanceId) {
        this.performanceId = performanceId;
    }

    public String getIsvalid() {
        return isvalid;
    }

    public void setIsvalid(String isvalid) {
        this.isvalid = isvalid;
    }

    public String getMlId() {
        return mlId;
    }

    public void setMlId(String mlId) {
        this.mlId = mlId;
    }
}
