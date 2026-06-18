package com.worldline.wcs.base.jpa.legacycss;

import com.worldline.wcs.base.jpa.legacycss.CreditRate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CreditRateRepository extends JpaRepository<CreditRate, String>, JpaSpecificationExecutor<CreditRate> {
}
