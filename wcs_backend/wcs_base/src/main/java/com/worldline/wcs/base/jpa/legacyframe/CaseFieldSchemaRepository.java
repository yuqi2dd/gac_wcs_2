package com.worldline.wcs.base.jpa.legacyframe;

import com.worldline.wcs.base.jpa.legacyframe.CaseFieldSchema;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CaseFieldSchemaRepository extends JpaRepository<CaseFieldSchema, CaseFieldSchemaId>, JpaSpecificationExecutor<CaseFieldSchema> {
}
