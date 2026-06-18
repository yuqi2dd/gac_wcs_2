package com.worldline.wcs.base.jpa.legacycc;

import java.io.Serializable;
import java.util.Objects;

public class AgentPaymentRateId implements Serializable {

    private String agentId;
    private String branch;
    private Integer hand;
    private String batchId;
    private String month;

    public AgentPaymentRateId() {
    }
    public String getAgentId() {        return agentId;    }    public void setAgentId(String agentId) {        this.agentId = agentId;    }    public String getBranch() {        return branch;    }    public void setBranch(String branch) {        this.branch = branch;    }    public Integer getHand() {        return hand;    }    public void setHand(Integer hand) {        this.hand = hand;    }    public String getBatchId() {        return batchId;    }    public void setBatchId(String batchId) {        this.batchId = batchId;    }    public String getMonth() {        return month;    }    public void setMonth(String month) {        this.month = month;    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof AgentPaymentRateId that)) {
            return false;
        }
        return Objects.equals(agentId, that.agentId) && Objects.equals(branch, that.branch) && Objects.equals(hand, that.hand) && Objects.equals(batchId, that.batchId) && Objects.equals(month, that.month);
    }

    @Override
    public int hashCode() {
        return Objects.hash(agentId, branch, hand, batchId, month);
    }
}
