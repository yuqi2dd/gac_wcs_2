package com.worldline.wcs.base.jpa.legacycc;

import com.worldline.wcs.base.jpa.legacycc.AgentBatchInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AgentBatchInfoRepository extends JpaRepository<AgentBatchInfo, String>, JpaSpecificationExecutor<AgentBatchInfo> {
}
