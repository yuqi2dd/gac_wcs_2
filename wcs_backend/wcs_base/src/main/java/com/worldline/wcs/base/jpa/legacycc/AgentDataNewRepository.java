package com.worldline.wcs.base.jpa.legacycc;

import com.worldline.wcs.base.jpa.legacycc.AgentDataNew;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AgentDataNewRepository extends JpaRepository<AgentDataNew, String>, JpaSpecificationExecutor<AgentDataNew> {
}
