package com.worldline.wcs.base.jpa.archive;

import com.worldline.wcs.base.jpa.archive.SmArchiveCaseTemp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface SmArchiveCaseTempRepository extends JpaRepository<SmArchiveCaseTemp, String>, JpaSpecificationExecutor<SmArchiveCaseTemp> {
}
