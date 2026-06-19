package com.worldline.wcs.base.jpa.collectioncode;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface SysCollectionRepository extends JpaRepository<SysCollection, String>, JpaSpecificationExecutor<SysCollection> {

    List<SysCollection> findByCaseIdOrderByCommitDateDesc(String caseId);
}
