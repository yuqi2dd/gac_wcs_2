package com.worldline.wcs.base.jpa.portfolio;

import com.worldline.wcs.base.jpa.portfolio.CfvPortfolio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CfvPortfolioRepository extends JpaRepository<CfvPortfolio, CfvPortfolioId>, JpaSpecificationExecutor<CfvPortfolio> {
}
