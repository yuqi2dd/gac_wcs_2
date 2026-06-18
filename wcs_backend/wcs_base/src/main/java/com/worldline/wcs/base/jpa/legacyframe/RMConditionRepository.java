package com.worldline.wcs.base.jpa.legacyframe;

import com.worldline.wcs.base.jpa.legacyframe.RMCondition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface RMConditionRepository extends JpaRepository<RMCondition, String>, JpaSpecificationExecutor<RMCondition> {
}
