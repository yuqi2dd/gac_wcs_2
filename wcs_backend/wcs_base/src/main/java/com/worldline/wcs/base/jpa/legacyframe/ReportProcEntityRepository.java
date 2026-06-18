package com.worldline.wcs.base.jpa.legacyframe;

import com.worldline.wcs.base.jpa.legacyframe.ReportProcEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ReportProcEntityRepository extends JpaRepository<ReportProcEntity, String>, JpaSpecificationExecutor<ReportProcEntity> {
}
