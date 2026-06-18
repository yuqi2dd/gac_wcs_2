package com.worldline.wcs.base.jpa.outautoassign;

import java.io.Serializable;
import java.util.Objects;

public class OutAutoAssignOcaId implements Serializable {

    private String ruleId;
    private String agentId;
    private String positionId;

    public OutAutoAssignOcaId() {
    }
    public String getRuleId() {        return ruleId;    }    public void setRuleId(String ruleId) {        this.ruleId = ruleId;    }    public String getAgentId() {        return agentId;    }    public void setAgentId(String agentId) {        this.agentId = agentId;    }    public String getPositionId() {        return positionId;    }    public void setPositionId(String positionId) {        this.positionId = positionId;    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof OutAutoAssignOcaId that)) {
            return false;
        }
        return Objects.equals(ruleId, that.ruleId) && Objects.equals(agentId, that.agentId) && Objects.equals(positionId, that.positionId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(ruleId, agentId, positionId);
    }
}
