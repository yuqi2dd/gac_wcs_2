package com.worldline.wcs.base.jpa.legacycc;

import com.worldline.wcs.base.jpa.legacycc.CallingStatHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CallingStatHistoryRepository extends JpaRepository<CallingStatHistory, Long>, JpaSpecificationExecutor<CallingStatHistory> {
}
