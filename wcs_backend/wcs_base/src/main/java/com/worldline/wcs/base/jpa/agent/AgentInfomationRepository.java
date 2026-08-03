package com.worldline.wcs.base.jpa.agent;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AgentInfomationRepository extends JpaRepository<AgentInfomation, String>, JpaSpecificationExecutor<AgentInfomation> {

    Optional<AgentInfomation> findFirstByPositionId(String positionId);
}
