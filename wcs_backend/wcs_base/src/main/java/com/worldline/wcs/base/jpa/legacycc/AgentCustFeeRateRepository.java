package com.worldline.wcs.base.jpa.legacycc;

import com.worldline.wcs.base.jpa.legacycc.AgentCustFeeRate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AgentCustFeeRateRepository extends JpaRepository<AgentCustFeeRate, String>, JpaSpecificationExecutor<AgentCustFeeRate> {
}
