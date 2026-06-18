package com.worldline.wcs.base.jpa.legacycc;

import com.worldline.wcs.base.jpa.legacycc.CreditInfoQueryRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CreditInfoQueryRequestRepository extends JpaRepository<CreditInfoQueryRequest, CreditInfoQueryRequestId>, JpaSpecificationExecutor<CreditInfoQueryRequest> {
}
