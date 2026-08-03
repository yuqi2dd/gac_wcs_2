package com.worldline.wcs.base.jpa.outautoassign;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/**
 * 外包自动派案记录仓储，支持分页动态条件查询。
 */
public interface OutAutoAssignLogRepository
        extends JpaRepository<OutAutoAssignLog, String>, JpaSpecificationExecutor<OutAutoAssignLog> {
}
