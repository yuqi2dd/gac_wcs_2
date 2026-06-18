package com.worldline.wcs.base.jpa.litiga;

import com.worldline.wcs.base.jpa.litiga.LitigaHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface LitigaHistoryRepository extends JpaRepository<LitigaHistory, String>, JpaSpecificationExecutor<LitigaHistory> {
}
