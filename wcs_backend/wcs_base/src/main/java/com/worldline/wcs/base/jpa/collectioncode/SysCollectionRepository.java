package com.worldline.wcs.base.jpa.collectioncode;

import com.worldline.wcs.base.jpa.collectioncode.SysCollection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface SysCollectionRepository extends JpaRepository<SysCollection, String>, JpaSpecificationExecutor<SysCollection> {
}
