package com.worldline.wcs.base.jpa.agentcommission;

import com.worldline.wcs.base.jpa.agentcommission.AgentCommissionFee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AgentCommissionFeeRepository extends JpaRepository<AgentCommissionFee, String>, JpaSpecificationExecutor<AgentCommissionFee> {
}
