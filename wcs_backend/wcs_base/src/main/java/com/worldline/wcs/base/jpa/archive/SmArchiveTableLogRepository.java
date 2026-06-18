package com.worldline.wcs.base.jpa.archive;

import com.worldline.wcs.base.jpa.archive.SmArchiveTableLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface SmArchiveTableLogRepository extends JpaRepository<SmArchiveTableLog, String>, JpaSpecificationExecutor<SmArchiveTableLog> {
}
