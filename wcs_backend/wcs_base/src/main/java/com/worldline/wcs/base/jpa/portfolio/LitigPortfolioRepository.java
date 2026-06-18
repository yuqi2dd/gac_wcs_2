package com.worldline.wcs.base.jpa.portfolio;

import com.worldline.wcs.base.jpa.portfolio.LitigPortfolio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface LitigPortfolioRepository extends JpaRepository<LitigPortfolio, LitigPortfolioId>, JpaSpecificationExecutor<LitigPortfolio> {
}
