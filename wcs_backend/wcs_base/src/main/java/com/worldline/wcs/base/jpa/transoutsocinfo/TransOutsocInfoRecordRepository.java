package com.worldline.wcs.base.jpa.transoutsocinfo;

import com.worldline.wcs.base.jpa.transoutsocinfo.TransOutsocInfoRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface TransOutsocInfoRecordRepository extends JpaRepository<TransOutsocInfoRecord, String>, JpaSpecificationExecutor<TransOutsocInfoRecord> {
}
