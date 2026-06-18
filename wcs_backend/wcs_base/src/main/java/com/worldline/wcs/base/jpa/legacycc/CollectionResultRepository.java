package com.worldline.wcs.base.jpa.legacycc;

import com.worldline.wcs.base.jpa.legacycc.CollectionResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CollectionResultRepository extends JpaRepository<CollectionResult, Integer>, JpaSpecificationExecutor<CollectionResult> {
}
