package com.worldline.wcs.base.jpa.strawbuyer;

import com.worldline.wcs.base.jpa.strawbuyer.StrawBuyer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface StrawBuyerRepository extends JpaRepository<StrawBuyer, String>, JpaSpecificationExecutor<StrawBuyer> {
}
