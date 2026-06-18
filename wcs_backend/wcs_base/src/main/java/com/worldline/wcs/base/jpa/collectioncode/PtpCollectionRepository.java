package com.worldline.wcs.base.jpa.collectioncode;

import com.worldline.wcs.base.jpa.collectioncode.PtpCollection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface PtpCollectionRepository extends JpaRepository<PtpCollection, String>, JpaSpecificationExecutor<PtpCollection> {
}
