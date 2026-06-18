package com.worldline.wcs.base.jpa.cms;

import com.worldline.wcs.base.jpa.cms.GacBpAddress;
import com.worldline.wcs.base.jpa.cms.GacBpAddressId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface GacBpAddressRepository extends JpaRepository<GacBpAddress, GacBpAddressId>, JpaSpecificationExecutor<GacBpAddress> {
}
