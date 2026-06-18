package com.worldline.wcs.base.jpa.legacycc;

import com.worldline.wcs.base.jpa.legacycc.CCFlag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CCFlagRepository extends JpaRepository<CCFlag, String>, JpaSpecificationExecutor<CCFlag> {
}
