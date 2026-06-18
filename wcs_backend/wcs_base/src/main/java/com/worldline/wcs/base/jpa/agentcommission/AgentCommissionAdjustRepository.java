package com.worldline.wcs.base.jpa.agentcommission;

import com.worldline.wcs.base.jpa.agentcommission.AgentCommissionAdjust;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AgentCommissionAdjustRepository extends JpaRepository<AgentCommissionAdjust, String>, JpaSpecificationExecutor<AgentCommissionAdjust> {
}
