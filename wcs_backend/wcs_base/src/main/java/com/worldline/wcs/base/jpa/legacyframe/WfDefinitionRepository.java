package com.worldline.wcs.base.jpa.legacyframe;

import com.worldline.wcs.base.jpa.legacyframe.WfDefinition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface WfDefinitionRepository extends JpaRepository<WfDefinition, String>, JpaSpecificationExecutor<WfDefinition> {
}
