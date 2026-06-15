package com.worldline.wcs.web.bizparameters.collectioncode;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CollectionCodeRepository extends JpaRepository<CollectionCode, String>, JpaSpecificationExecutor<CollectionCode> {
}

