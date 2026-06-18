package com.worldline.wcs.base.jpa.legacycc;

import com.worldline.wcs.base.jpa.legacycc.AgentPaymentRate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AgentPaymentRateRepository extends JpaRepository<AgentPaymentRate, AgentPaymentRateId>, JpaSpecificationExecutor<AgentPaymentRate> {
}
