package com.worldline.wcs.base.jpa.fieldcity;

import com.worldline.wcs.base.jpa.fieldcity.CityCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CityCodeRepository extends JpaRepository<CityCode, String>, JpaSpecificationExecutor<CityCode> {
}
