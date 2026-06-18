package com.worldline.wcs.base.jpa.legacycc;

import com.worldline.wcs.base.jpa.legacycc.TransTypeMap;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface TransTypeMapRepository extends JpaRepository<TransTypeMap, String>, JpaSpecificationExecutor<TransTypeMap> {
}
