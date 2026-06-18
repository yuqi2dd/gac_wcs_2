package com.worldline.wcs.base.jpa.financialproduct;

import com.worldline.wcs.base.jpa.financialproduct.FinancialProduct;
import java.math.BigDecimal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface FinancialProductRepository extends JpaRepository<FinancialProduct, BigDecimal>, JpaSpecificationExecutor<FinancialProduct> {
}
