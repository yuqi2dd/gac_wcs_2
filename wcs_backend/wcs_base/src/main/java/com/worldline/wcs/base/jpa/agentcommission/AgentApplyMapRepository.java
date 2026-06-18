package com.worldline.wcs.base.jpa.agentcommission;

import com.worldline.wcs.base.jpa.agentcommission.AgentApplyMap;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AgentApplyMapRepository extends JpaRepository<AgentApplyMap, String>, JpaSpecificationExecutor<AgentApplyMap> {
}
