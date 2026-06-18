package com.worldline.wcs.base.jpa.repossession;

import com.worldline.wcs.base.jpa.repossession.BdOutsourcingRepossession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface BdOutsourcingRepossessionRepository extends JpaRepository<BdOutsourcingRepossession, String>, JpaSpecificationExecutor<BdOutsourcingRepossession> {
}
