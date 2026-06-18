package com.worldline.wcs.base.jpa.agentcommission;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "PM_AGENT_Apply_Map")
public class AgentApplyMap {

    @Id
    @Column(name = "ID", length = 32)
    private String id;

    @Column(name = "FEE_ID")
    private String feeId;

    @Column(name = "APPLY_ID")
    private String applyId;

    @Column(name = "state")
    private String state;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getFeeId() {
        return feeId;
    }

    public void setFeeId(String feeId) {
        this.feeId = feeId;
    }

    public String getApplyId() {
        return applyId;
    }

    public void setApplyId(String applyId) {
        this.applyId = applyId;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }
}
