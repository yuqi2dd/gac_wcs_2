package com.worldline.wcs.base.jpa.outsource;

import com.worldline.wcs.base.jpa.outsource.OutsourceCity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface OutsourceCityRepository extends JpaRepository<OutsourceCity, OutsourceCityId>, JpaSpecificationExecutor<OutsourceCity> {
}
