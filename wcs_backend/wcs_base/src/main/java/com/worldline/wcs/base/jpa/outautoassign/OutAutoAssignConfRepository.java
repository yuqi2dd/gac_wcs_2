package com.worldline.wcs.base.jpa.outautoassign;

import com.worldline.wcs.base.jpa.outautoassign.OutAutoAssignConf;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface OutAutoAssignConfRepository extends JpaRepository<OutAutoAssignConf, String>, JpaSpecificationExecutor<OutAutoAssignConf> {
}
