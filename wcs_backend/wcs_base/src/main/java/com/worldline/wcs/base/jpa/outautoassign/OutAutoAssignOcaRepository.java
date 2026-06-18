package com.worldline.wcs.base.jpa.outautoassign;

import com.worldline.wcs.base.jpa.outautoassign.OutAutoAssignOca;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface OutAutoAssignOcaRepository extends JpaRepository<OutAutoAssignOca, OutAutoAssignOcaId>, JpaSpecificationExecutor<OutAutoAssignOca> {
}
