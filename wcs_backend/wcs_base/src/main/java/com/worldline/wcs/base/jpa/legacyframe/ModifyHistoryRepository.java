package com.worldline.wcs.base.jpa.legacyframe;

import com.worldline.wcs.base.jpa.legacyframe.ModifyHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ModifyHistoryRepository extends JpaRepository<ModifyHistory, Integer>, JpaSpecificationExecutor<ModifyHistory> {
}
