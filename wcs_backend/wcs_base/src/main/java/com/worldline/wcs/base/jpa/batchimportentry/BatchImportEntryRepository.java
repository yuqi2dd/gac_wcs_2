package com.worldline.wcs.base.jpa.batchimportentry;

import com.worldline.wcs.base.jpa.batchimportentry.BatchImportEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface BatchImportEntryRepository extends JpaRepository<BatchImportEntry, String>, JpaSpecificationExecutor<BatchImportEntry> {
}
