package com.worldline.wcs.base.jpa.legacycss;

import com.worldline.wcs.base.jpa.legacycss.CityInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CityInfoRepository extends JpaRepository<CityInfo, String>, JpaSpecificationExecutor<CityInfo> {
}
