package com.worldline.wcs.base.jpa.collectioncode;

import com.worldline.wcs.base.jpa.collectioncode.CollectionCodeMap;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CollectionCodeMapRepository extends JpaRepository<CollectionCodeMap, String>, JpaSpecificationExecutor<CollectionCodeMap> {
}
