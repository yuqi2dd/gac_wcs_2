package com.worldline.wcs.base.jpa.legacyframe;

import com.worldline.wcs.base.jpa.legacyframe.ActionSchema;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ActionSchemaRepository extends JpaRepository<ActionSchema, ActionSchemaId>, JpaSpecificationExecutor<ActionSchema> {
}
