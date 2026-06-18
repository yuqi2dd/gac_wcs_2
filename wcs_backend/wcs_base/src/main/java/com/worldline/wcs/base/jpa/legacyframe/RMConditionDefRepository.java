package com.worldline.wcs.base.jpa.legacyframe;

import com.worldline.wcs.base.jpa.legacyframe.RMConditionDef;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface RMConditionDefRepository extends JpaRepository<RMConditionDef, String>, JpaSpecificationExecutor<RMConditionDef> {
}
