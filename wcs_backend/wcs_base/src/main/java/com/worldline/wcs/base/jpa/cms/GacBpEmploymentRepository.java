package com.worldline.wcs.base.jpa.cms;

import com.worldline.wcs.base.jpa.cms.GacBpEmployment;
import com.worldline.wcs.base.jpa.cms.GacBpEmploymentId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface GacBpEmploymentRepository extends JpaRepository<GacBpEmployment, GacBpEmploymentId>, JpaSpecificationExecutor<GacBpEmployment> {
}
