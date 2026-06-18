package com.worldline.wcs.base.jpa.contractbp;

import com.worldline.wcs.base.jpa.contractbp.GacContractBp;
import com.worldline.wcs.base.jpa.contractbp.GacContractBpId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface GacContractBpRepository extends JpaRepository<GacContractBp, GacContractBpId>, JpaSpecificationExecutor<GacContractBp> {
}
