package com.worldline.wcs.base.jpa.legacycc;

import com.worldline.wcs.base.jpa.legacycc.CallingStatQueryLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CallingStatQueryLogRepository extends JpaRepository<CallingStatQueryLog, Integer>, JpaSpecificationExecutor<CallingStatQueryLog> {
}
