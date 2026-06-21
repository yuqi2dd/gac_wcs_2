package com.worldline.wcs.base.jpa.carinfo;

import com.worldline.wcs.base.jpa.carinfo.CarInfo;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CarInfoRepository extends JpaRepository<CarInfo, String>, JpaSpecificationExecutor<CarInfo> {

    List<CarInfo> findTop3ByCaseIdAndCreateTimeIsNotNullOrderByCreateTimeDesc(String caseId);
}
