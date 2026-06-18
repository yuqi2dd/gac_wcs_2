package com.worldline.wcs.base.jpa.collectioncode;

import com.worldline.wcs.base.jpa.collectioncode.LoseCollectionRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface LoseCollectionRecordRepository extends JpaRepository<LoseCollectionRecord, String>, JpaSpecificationExecutor<LoseCollectionRecord> {
}
