package com.worldline.wcs.base.jpa.outautoassign;

import com.worldline.wcs.base.jpa.outautoassign.OutAutoAssignLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface OutAutoAssignLogRepository extends JpaRepository<OutAutoAssignLog, String>, JpaSpecificationExecutor<OutAutoAssignLog> {
}
