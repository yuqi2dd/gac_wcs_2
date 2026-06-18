package com.worldline.wcs.base.jpa.legacycc;

import com.worldline.wcs.base.jpa.legacycc.TriadRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface TriadRecordRepository extends JpaRepository<TriadRecord, String>, JpaSpecificationExecutor<TriadRecord> {
}
