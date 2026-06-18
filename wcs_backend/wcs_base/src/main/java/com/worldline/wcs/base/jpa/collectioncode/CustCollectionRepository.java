package com.worldline.wcs.base.jpa.collectioncode;

import com.worldline.wcs.base.jpa.collectioncode.CustCollection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CustCollectionRepository extends JpaRepository<CustCollection, String>, JpaSpecificationExecutor<CustCollection> {
}
