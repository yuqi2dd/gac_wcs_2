package com.worldline.wcs.base.jpa.buyerprice;

import com.worldline.wcs.base.jpa.buyerprice.BuyerPrice;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface BuyerPriceRepository extends JpaRepository<BuyerPrice, String>, JpaSpecificationExecutor<BuyerPrice> {
    List<BuyerPrice> findByCaseIdOrderByBuyerPriceDescAddTimeDesc(String caseId);
}
