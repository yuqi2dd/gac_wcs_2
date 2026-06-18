package com.worldline.wcs.base.jpa.caseflag;

import com.worldline.wcs.base.jpa.caseflag.CaseFlag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CaseFlagRepository extends JpaRepository<CaseFlag, String>, JpaSpecificationExecutor<CaseFlag> {
}
