package com.worldline.wcs.base.jpa.operationlink;

import com.worldline.wcs.base.jpa.operationlink.OperationDefinition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface OperationDefinitionRepository extends JpaRepository<OperationDefinition, String>, JpaSpecificationExecutor<OperationDefinition> {
}
