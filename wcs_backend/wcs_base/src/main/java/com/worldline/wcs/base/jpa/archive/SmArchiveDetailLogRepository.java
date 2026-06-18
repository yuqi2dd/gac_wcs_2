package com.worldline.wcs.base.jpa.archive;

import com.worldline.wcs.base.jpa.archive.SmArchiveDetailLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface SmArchiveDetailLogRepository extends JpaRepository<SmArchiveDetailLog, String>, JpaSpecificationExecutor<SmArchiveDetailLog> {
}
