package com.worldline.wcs.base.jpa.agentrate;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AgentRateRepository extends JpaRepository<AgentRate, String>, JpaSpecificationExecutor<AgentRate> {
}
