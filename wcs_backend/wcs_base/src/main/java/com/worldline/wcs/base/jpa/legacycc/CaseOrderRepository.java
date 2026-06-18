package com.worldline.wcs.base.jpa.legacycc;

import com.worldline.wcs.base.jpa.legacycc.CaseOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CaseOrderRepository extends JpaRepository<CaseOrder, Long>, JpaSpecificationExecutor<CaseOrder> {
}
