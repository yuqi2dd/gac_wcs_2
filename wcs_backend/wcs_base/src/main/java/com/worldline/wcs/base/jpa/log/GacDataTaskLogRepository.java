package com.worldline.wcs.base.jpa.log;

import com.worldline.wcs.base.jpa.log.GacDataTaskLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface GacDataTaskLogRepository extends JpaRepository<GacDataTaskLog, GacDataTaskLogId>, JpaSpecificationExecutor<GacDataTaskLog> {
}
