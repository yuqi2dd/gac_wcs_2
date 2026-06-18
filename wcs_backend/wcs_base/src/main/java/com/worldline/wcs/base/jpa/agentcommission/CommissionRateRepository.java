package com.worldline.wcs.base.jpa.agentcommission;

import com.worldline.wcs.base.jpa.agentcommission.CommissionRate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CommissionRateRepository extends JpaRepository<CommissionRate, String>, JpaSpecificationExecutor<CommissionRate> {
}
