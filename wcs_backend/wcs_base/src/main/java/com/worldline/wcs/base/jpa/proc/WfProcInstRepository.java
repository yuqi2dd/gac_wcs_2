package com.worldline.wcs.base.jpa.proc;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface WfProcInstRepository extends JpaRepository<WfProcInst, String>, JpaSpecificationExecutor<WfProcInst> {

    long countByCaseId(String caseId);

    Page<WfProcInst> findByCaseId(String caseId, Pageable pageable);
}
