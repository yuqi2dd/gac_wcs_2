package com.worldline.wcs.base.jpa.outautoassign;

import com.worldline.wcs.base.jpa.outautoassign.ExportDownloadLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ExportDownloadLogRepository extends JpaRepository<ExportDownloadLog, String>, JpaSpecificationExecutor<ExportDownloadLog> {
}
