package com.worldline.wcs.base.jpa.legacyframe;

import com.worldline.wcs.base.jpa.legacyframe.ReportProcDef;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ReportProcDefRepository extends JpaRepository<ReportProcDef, String>, JpaSpecificationExecutor<ReportProcDef> {
}
