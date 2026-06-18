package com.worldline.wcs.base.jpa.legacycc;

import com.worldline.wcs.base.jpa.legacycc.RemindCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface RemindCodeRepository extends JpaRepository<RemindCode, String>, JpaSpecificationExecutor<RemindCode> {
}
