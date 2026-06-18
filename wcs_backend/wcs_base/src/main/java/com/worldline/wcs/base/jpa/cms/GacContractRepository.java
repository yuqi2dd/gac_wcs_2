package com.worldline.wcs.base.jpa.cms;

import com.worldline.wcs.base.jpa.cms.GacContract;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface GacContractRepository extends JpaRepository<GacContract, Long>, JpaSpecificationExecutor<GacContract> {
}
