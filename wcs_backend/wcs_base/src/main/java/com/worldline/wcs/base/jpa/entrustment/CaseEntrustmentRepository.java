package com.worldline.wcs.base.jpa.entrustment;

import com.worldline.wcs.base.jpa.entrustment.CaseEntrustment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CaseEntrustmentRepository extends JpaRepository<CaseEntrustment, String>, JpaSpecificationExecutor<CaseEntrustment> {
}
