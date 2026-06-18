package com.worldline.wcs.base.jpa.agentcommission;

import com.worldline.wcs.base.jpa.agentcommission.AgentCommissionInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AgentCommissionInfoRepository extends JpaRepository<AgentCommissionInfo, String>, JpaSpecificationExecutor<AgentCommissionInfo> {
}
