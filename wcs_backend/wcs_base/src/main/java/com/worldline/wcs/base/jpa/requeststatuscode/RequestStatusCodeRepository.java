package com.worldline.wcs.base.jpa.requeststatuscode;

import com.worldline.wcs.base.jpa.requeststatuscode.RequestStatusCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface RequestStatusCodeRepository extends JpaRepository<RequestStatusCode, String>, JpaSpecificationExecutor<RequestStatusCode> {
}
