package com.worldline.wcs.base.jpa.portfoliofreq;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface PortfolioFreqRepository extends JpaRepository<PortfolioFreq, String>, JpaSpecificationExecutor<PortfolioFreq> {
}
