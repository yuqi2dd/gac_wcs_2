package com.worldline.wcs.base.jpa.portfolio;

import com.worldline.wcs.base.jpa.portfolio.OutsrcPortfolio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface OutsrcPortfolioRepository extends JpaRepository<OutsrcPortfolio, OutsrcPortfolioId>, JpaSpecificationExecutor<OutsrcPortfolio> {
}
