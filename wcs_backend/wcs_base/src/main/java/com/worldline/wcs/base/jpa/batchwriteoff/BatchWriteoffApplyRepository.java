package com.worldline.wcs.base.jpa.batchwriteoff;

import com.worldline.wcs.base.jpa.batchwriteoff.BatchWriteoffApply;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface BatchWriteoffApplyRepository extends JpaRepository<BatchWriteoffApply, String>, JpaSpecificationExecutor<BatchWriteoffApply> {
}
