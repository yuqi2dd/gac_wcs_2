package com.worldline.wcs.base.jpa.archive;

import com.worldline.wcs.base.jpa.archive.PmSyncBpTemp;
import com.worldline.wcs.base.jpa.archive.PmSyncBpTempId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface PmSyncBpTempRepository extends JpaRepository<PmSyncBpTemp, PmSyncBpTempId>, JpaSpecificationExecutor<PmSyncBpTemp> {
}
