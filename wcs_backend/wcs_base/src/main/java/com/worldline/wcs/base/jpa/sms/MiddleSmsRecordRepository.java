package com.worldline.wcs.base.jpa.sms;

import com.worldline.wcs.base.jpa.sms.MiddleSmsRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface MiddleSmsRecordRepository extends JpaRepository<MiddleSmsRecord, Long>, JpaSpecificationExecutor<MiddleSmsRecord> {
}
