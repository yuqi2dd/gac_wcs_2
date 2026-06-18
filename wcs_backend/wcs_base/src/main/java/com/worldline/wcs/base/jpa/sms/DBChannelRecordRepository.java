package com.worldline.wcs.base.jpa.sms;

import com.worldline.wcs.base.jpa.sms.DBChannelRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface DBChannelRecordRepository extends JpaRepository<DBChannelRecord, String>, JpaSpecificationExecutor<DBChannelRecord> {
}
