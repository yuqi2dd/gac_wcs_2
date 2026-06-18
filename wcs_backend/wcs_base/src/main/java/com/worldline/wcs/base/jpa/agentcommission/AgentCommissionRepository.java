package com.worldline.wcs.base.jpa.agentcommission;

import com.worldline.wcs.base.jpa.agentcommission.AgentCommission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AgentCommissionRepository extends JpaRepository<AgentCommission, String>, JpaSpecificationExecutor<AgentCommission> {
}
