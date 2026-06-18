package com.worldline.wcs.base.jpa.legacycc;

import com.worldline.wcs.base.jpa.legacycc.RegionInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface RegionInfoRepository extends JpaRepository<RegionInfo, String>, JpaSpecificationExecutor<RegionInfo> {
}
