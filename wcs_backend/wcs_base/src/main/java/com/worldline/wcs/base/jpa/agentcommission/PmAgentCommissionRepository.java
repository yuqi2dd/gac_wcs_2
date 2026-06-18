package com.worldline.wcs.base.jpa.agentcommission;

import com.worldline.wcs.base.jpa.agentcommission.PmAgentCommission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface PmAgentCommissionRepository extends JpaRepository<PmAgentCommission, String>, JpaSpecificationExecutor<PmAgentCommission> {
}
