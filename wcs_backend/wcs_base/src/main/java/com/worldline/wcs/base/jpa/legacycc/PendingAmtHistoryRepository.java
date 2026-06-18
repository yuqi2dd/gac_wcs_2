package com.worldline.wcs.base.jpa.legacycc;

import com.worldline.wcs.base.jpa.legacycc.PendingAmtHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface PendingAmtHistoryRepository extends JpaRepository<PendingAmtHistory, PendingAmtHistoryId>, JpaSpecificationExecutor<PendingAmtHistory> {
}
