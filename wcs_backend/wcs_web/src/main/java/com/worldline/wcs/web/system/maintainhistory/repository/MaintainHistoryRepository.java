package com.worldline.wcs.web.system.maintainhistory.repository;

import com.worldline.wcs.web.system.maintainhistory.entity.MaintainHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface MaintainHistoryRepository extends JpaRepository<MaintainHistory, String>, JpaSpecificationExecutor<MaintainHistory> {
}
