package com.worldline.wcs.base.jpa.legacycc;

import com.worldline.wcs.base.jpa.legacycc.CvTaskLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CvTaskLogRepository extends JpaRepository<CvTaskLog, String>, JpaSpecificationExecutor<CvTaskLog> {
}
