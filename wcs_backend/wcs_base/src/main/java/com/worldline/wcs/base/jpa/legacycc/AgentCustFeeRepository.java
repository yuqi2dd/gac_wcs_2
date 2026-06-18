package com.worldline.wcs.base.jpa.legacycc;

import com.worldline.wcs.base.jpa.legacycc.AgentCustFee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AgentCustFeeRepository extends JpaRepository<AgentCustFee, String>, JpaSpecificationExecutor<AgentCustFee> {
}
