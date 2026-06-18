package com.worldline.wcs.base.jpa.litiga;

import com.worldline.wcs.base.jpa.litiga.BDLitigaRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface BDLitigaRecordRepository extends JpaRepository<BDLitigaRecord, String>, JpaSpecificationExecutor<BDLitigaRecord> {
}
