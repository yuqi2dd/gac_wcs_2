package com.worldline.wcs.base.jpa.agentcommission;

import com.worldline.wcs.base.jpa.agentcommission.AgentCommissionApply;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AgentCommissionApplyRepository extends JpaRepository<AgentCommissionApply, String>, JpaSpecificationExecutor<AgentCommissionApply> {
}
