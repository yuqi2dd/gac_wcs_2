package com.worldline.wcs.base.jpa.reassignps;

import com.worldline.wcs.base.jpa.reassignps.PsReasignHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface PsReasignHistoryRepository extends JpaRepository<PsReasignHistory, String>, JpaSpecificationExecutor<PsReasignHistory> {
}
