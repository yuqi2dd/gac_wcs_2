package com.worldline.wcs.base.jpa.carinfo;

import com.worldline.wcs.base.jpa.carinfo.CarInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CarInfoRepository extends JpaRepository<CarInfo, String>, JpaSpecificationExecutor<CarInfo> {
}
