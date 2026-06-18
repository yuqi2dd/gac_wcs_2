package com.worldline.wcs.base.jpa.archive;

import com.worldline.wcs.base.jpa.archive.SmArchiveRestoreCaseTemp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface SmArchiveRestoreCaseTempRepository extends JpaRepository<SmArchiveRestoreCaseTemp, String>, JpaSpecificationExecutor<SmArchiveRestoreCaseTemp> {
}
