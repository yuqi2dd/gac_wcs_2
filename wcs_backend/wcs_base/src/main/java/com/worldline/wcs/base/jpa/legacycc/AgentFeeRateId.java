package com.worldline.wcs.base.jpa.legacycc;

import java.io.Serializable;
import java.util.Objects;

public class AgentFeeRateId implements Serializable {

    private String agentId;
    private String branch;
    private Integer hand;

    public AgentFeeRateId() {
    }
    public String getAgentId() {        return agentId;    }    public void setAgentId(String agentId) {        this.agentId = agentId;    }    public String getBranch() {        return branch;    }    public void setBranch(String branch) {        this.branch = branch;    }    public Integer getHand() {        return hand;    }    public void setHand(Integer hand) {        this.hand = hand;    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof AgentFeeRateId that)) {
            return false;
        }
        return Objects.equals(agentId, that.agentId) && Objects.equals(branch, that.branch) && Objects.equals(hand, that.hand);
    }

    @Override
    public int hashCode() {
        return Objects.hash(agentId, branch, hand);
    }
}
