package com.worldline.wcs.base.jpa.legacyframe;

import com.worldline.wcs.base.jpa.legacyframe.RuleSetTypeInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface RuleSetTypeInfoRepository extends JpaRepository<RuleSetTypeInfo, String>, JpaSpecificationExecutor<RuleSetTypeInfo> {
}
