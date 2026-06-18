package com.worldline.wcs.base.jpa.legacyframe;

import com.worldline.wcs.base.jpa.legacyframe.RuleSetInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface RuleSetInfoRepository extends JpaRepository<RuleSetInfo, String>, JpaSpecificationExecutor<RuleSetInfo> {
}
