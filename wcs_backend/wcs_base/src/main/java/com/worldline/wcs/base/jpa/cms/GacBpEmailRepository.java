package com.worldline.wcs.base.jpa.cms;

import com.worldline.wcs.base.jpa.cms.GacBpEmail;
import com.worldline.wcs.base.jpa.cms.GacBpEmailId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface GacBpEmailRepository extends JpaRepository<GacBpEmail, GacBpEmailId>, JpaSpecificationExecutor<GacBpEmail> {
}
