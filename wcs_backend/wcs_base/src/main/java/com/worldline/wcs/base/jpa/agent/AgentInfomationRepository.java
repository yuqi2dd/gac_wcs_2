package com.worldline.wcs.base.jpa.agent;

import com.worldline.wcs.base.jpa.agent.AgentInfomation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AgentInfomationRepository extends JpaRepository<AgentInfomation, String>, JpaSpecificationExecutor<AgentInfomation> {
}
