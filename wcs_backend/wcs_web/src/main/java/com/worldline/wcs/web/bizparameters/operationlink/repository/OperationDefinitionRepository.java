package com.worldline.wcs.web.bizparameters.operationlink.repository;

import com.worldline.wcs.web.bizparameters.operationlink.entity.OperationDefinition;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OperationDefinitionRepository extends JpaRepository<OperationDefinition, String> {
}
