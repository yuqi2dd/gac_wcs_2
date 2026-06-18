package com.worldline.wcs.base.jpa.cms;

import com.worldline.wcs.base.jpa.cms.GacBpPhone;
import com.worldline.wcs.base.jpa.cms.GacBpPhoneId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface GacBpPhoneRepository extends JpaRepository<GacBpPhone, GacBpPhoneId>, JpaSpecificationExecutor<GacBpPhone> {
}
