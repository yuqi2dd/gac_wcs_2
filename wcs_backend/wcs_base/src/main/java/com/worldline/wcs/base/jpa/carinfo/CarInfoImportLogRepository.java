package com.worldline.wcs.base.jpa.carinfo;

import com.worldline.wcs.base.jpa.carinfo.CarInfoImportLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CarInfoImportLogRepository extends JpaRepository<CarInfoImportLog, String>, JpaSpecificationExecutor<CarInfoImportLog> {
}
