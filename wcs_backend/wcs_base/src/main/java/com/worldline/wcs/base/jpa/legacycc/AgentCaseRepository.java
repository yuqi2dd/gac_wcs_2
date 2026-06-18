package com.worldline.wcs.base.jpa.legacycc;

import com.worldline.wcs.base.jpa.legacycc.AgentCase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AgentCaseRepository extends JpaRepository<AgentCase, Integer>, JpaSpecificationExecutor<AgentCase> {
}
