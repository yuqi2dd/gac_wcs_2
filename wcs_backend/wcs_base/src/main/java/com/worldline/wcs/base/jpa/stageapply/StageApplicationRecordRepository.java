package com.worldline.wcs.base.jpa.stageapply;

import com.worldline.wcs.base.jpa.stageapply.StageApplicationRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface StageApplicationRecordRepository extends JpaRepository<StageApplicationRecord, String>, JpaSpecificationExecutor<StageApplicationRecord> {
}
