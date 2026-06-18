package com.worldline.wcs.base.jpa.cms;

import com.worldline.wcs.base.jpa.cms.GacBpOthrCnctPrsn;
import com.worldline.wcs.base.jpa.cms.GacBpOthrCnctPrsnId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface GacBpOthrCnctPrsnRepository extends JpaRepository<GacBpOthrCnctPrsn, GacBpOthrCnctPrsnId>, JpaSpecificationExecutor<GacBpOthrCnctPrsn> {
}
