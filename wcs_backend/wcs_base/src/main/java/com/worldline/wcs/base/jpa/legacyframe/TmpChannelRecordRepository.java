package com.worldline.wcs.base.jpa.legacyframe;

import com.worldline.wcs.base.jpa.legacyframe.TmpChannelRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface TmpChannelRecordRepository extends JpaRepository<TmpChannelRecord, String>, JpaSpecificationExecutor<TmpChannelRecord> {
}
