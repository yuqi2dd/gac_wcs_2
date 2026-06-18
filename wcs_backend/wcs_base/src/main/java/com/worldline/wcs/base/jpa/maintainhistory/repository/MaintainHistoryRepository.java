package com.worldline.wcs.base.jpa.maintainhistory.repository;

import com.worldline.wcs.base.jpa.maintainhistory.entity.MaintainHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface MaintainHistoryRepository extends JpaRepository<MaintainHistory, String>, JpaSpecificationExecutor<MaintainHistory> {
}
