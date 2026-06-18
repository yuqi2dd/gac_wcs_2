package com.worldline.wcs.base.jpa.legacycc;

import com.worldline.wcs.base.jpa.legacycc.AgentProlong;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AgentProlongRepository extends JpaRepository<AgentProlong, Integer>, JpaSpecificationExecutor<AgentProlong> {
}
