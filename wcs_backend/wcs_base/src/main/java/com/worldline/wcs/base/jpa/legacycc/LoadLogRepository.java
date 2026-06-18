package com.worldline.wcs.base.jpa.legacycc;

import com.worldline.wcs.base.jpa.legacycc.LoadLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface LoadLogRepository extends JpaRepository<LoadLog, Integer>, JpaSpecificationExecutor<LoadLog> {
}
