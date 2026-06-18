package com.worldline.wcs.base.jpa.archive;

import com.worldline.wcs.base.jpa.archive.SmArchiveCaseDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface SmArchiveCaseDetailRepository extends JpaRepository<SmArchiveCaseDetail, String>, JpaSpecificationExecutor<SmArchiveCaseDetail> {
}
