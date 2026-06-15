package com.worldline.wcs.web.bizparameters.agentrate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "BD_AGENT_INFOMATION")
public class AgentInfo {

    @Id
    @Column(name = "AGENT_ID", nullable = false, length = 10)
    private String agentId;

    @Column(name = "AGENT_NAME", length = 255)
    private String agentName;

    public String getAgentId() {
        return agentId;
    }

    public void setAgentId(String agentId) {
        this.agentId = agentId;
    }

    public String getAgentName() {
        return agentName;
    }

    public void setAgentName(String agentName) {
        this.agentName = agentName;
    }
}
