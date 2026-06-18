package com.worldline.wcs.base.jpa.strawbuyer;

import com.worldline.wcs.base.jpa.strawbuyer.StrawBuyer;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface StrawBuyerRepository extends JpaRepository<StrawBuyer, String>, JpaSpecificationExecutor<StrawBuyer> {
    Optional<StrawBuyer> findFirstByCaseId(String caseId);
}
