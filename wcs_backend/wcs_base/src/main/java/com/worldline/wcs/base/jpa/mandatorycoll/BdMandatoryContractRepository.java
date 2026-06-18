package com.worldline.wcs.base.jpa.mandatorycoll;

import com.worldline.wcs.base.jpa.mandatorycoll.BdMandatoryContract;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface BdMandatoryContractRepository extends JpaRepository<BdMandatoryContract, String>, JpaSpecificationExecutor<BdMandatoryContract> {
}
