package com.worldline.wcs.base.jpa.archive;

import com.worldline.wcs.base.jpa.archive.SmArchiveCaseStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface SmArchiveCaseStatusRepository extends JpaRepository<SmArchiveCaseStatus, String>, JpaSpecificationExecutor<SmArchiveCaseStatus> {
}
