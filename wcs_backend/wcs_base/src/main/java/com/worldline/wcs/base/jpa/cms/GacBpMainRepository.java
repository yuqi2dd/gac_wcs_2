package com.worldline.wcs.base.jpa.cms;

import com.worldline.wcs.base.jpa.cms.GacBpMain;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface GacBpMainRepository extends JpaRepository<GacBpMain, Long>, JpaSpecificationExecutor<GacBpMain> {
}
