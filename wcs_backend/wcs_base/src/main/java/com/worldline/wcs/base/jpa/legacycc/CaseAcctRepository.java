package com.worldline.wcs.base.jpa.legacycc;

import com.worldline.wcs.base.jpa.legacycc.CaseAcct;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CaseAcctRepository extends JpaRepository<CaseAcct, String>, JpaSpecificationExecutor<CaseAcct> {
}
