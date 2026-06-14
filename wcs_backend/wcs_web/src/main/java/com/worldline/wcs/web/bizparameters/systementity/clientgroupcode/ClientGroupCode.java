package com.worldline.wcs.web.bizparameters.systementity.clientgroupcode;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.sql.Timestamp;

@Entity
@Table(name = "CT_SENSITIVE_CLIENT_GROUP")
public class ClientGroupCode {

    @Id
    @Column(name = "CLIENT_GROUP_ID", length = 5, nullable = false)
    private String clientGroupId;

    @Column(name = "CLIENT_GROUP_NAME", length = 50)
    private String clientGroupName;

    @Column(name = "DESCRIPTION")
    private String description;

    @Column(name = "UPDATE_USER_ID")
    private String updateUserId;

    @Column(name = "UPDATE_DT")
    private Timestamp updateDt;

    public String getClientGroupId() {
        return clientGroupId;
    }

    public void setClientGroupId(String clientGroupId) {
        this.clientGroupId = clientGroupId;
    }

    public String getClientGroupName() {
        return clientGroupName;
    }

    public void setClientGroupName(String clientGroupName) {
        this.clientGroupName = clientGroupName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getUpdateUserId() {
        return updateUserId;
    }

    public void setUpdateUserId(String updateUserId) {
        this.updateUserId = updateUserId;
    }

    public Timestamp getUpdateDt() {
        return updateDt;
    }

    public void setUpdateDt(Timestamp updateDt) {
        this.updateDt = updateDt;
    }
}
