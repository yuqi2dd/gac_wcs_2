package com.worldline.wcs.web.bizparameters.systementity.cityregion;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CityRegionRepository extends JpaRepository<CityRegion, String>, JpaSpecificationExecutor<CityRegion> {
}
