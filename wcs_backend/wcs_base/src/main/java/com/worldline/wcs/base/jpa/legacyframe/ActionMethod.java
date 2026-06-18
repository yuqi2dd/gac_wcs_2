package com.worldline.wcs.base.jpa.legacyframe;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "CT_ACTION_METHOD")
public class ActionMethod {

    @Id
    @Column(name = "ACTION_METHOD_ID", length = 8)
    private String actionMethodId;

    @Column(name = "ACTION_METHOD_NAME", nullable = false, length = 20)
    private String actionMethodName;

    @Column(name = "ACTION_METHOD_DESC", length = 40)
    private String actionMethodDesc;

    @Column(name = "ISVALID", nullable = false, length = 1)
    private String isvalid;

    public String getActionMethodId() {
        return actionMethodId;
    }

    public void setActionMethodId(String actionMethodId) {
        this.actionMethodId = actionMethodId;
    }

    public String getActionMethodName() {
        return actionMethodName;
    }

    public void setActionMethodName(String actionMethodName) {
        this.actionMethodName = actionMethodName;
    }

    public String getActionMethodDesc() {
        return actionMethodDesc;
    }

    public void setActionMethodDesc(String actionMethodDesc) {
        this.actionMethodDesc = actionMethodDesc;
    }

    public String getIsvalid() {
        return isvalid;
    }

    public void setIsvalid(String isvalid) {
        this.isvalid = isvalid;
    }
}
