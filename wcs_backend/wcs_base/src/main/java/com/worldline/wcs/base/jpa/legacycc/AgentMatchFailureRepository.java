package com.worldline.wcs.base.jpa.legacycc;

import com.worldline.wcs.base.jpa.legacycc.AgentMatchFailure;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AgentMatchFailureRepository extends JpaRepository<AgentMatchFailure, String>, JpaSpecificationExecutor<AgentMatchFailure> {
}
