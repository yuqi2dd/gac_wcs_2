package com.worldline.wcs.base.jpa.legacyframe;

import com.worldline.wcs.base.jpa.legacyframe.RoleReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface RoleReportRepository extends JpaRepository<RoleReport, Integer>, JpaSpecificationExecutor<RoleReport> {
}
