package com.worldline.wcs.base.jpa.legacycc;

import com.worldline.wcs.base.jpa.legacycc.AgentBatch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AgentBatchRepository extends JpaRepository<AgentBatch, String>, JpaSpecificationExecutor<AgentBatch> {
}
