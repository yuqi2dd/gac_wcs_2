package com.worldline.wcs.base.jpa.field;

import com.worldline.wcs.base.jpa.field.CfvRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CfvRecordRepository extends JpaRepository<CfvRecord, String>, JpaSpecificationExecutor<CfvRecord> {
}
