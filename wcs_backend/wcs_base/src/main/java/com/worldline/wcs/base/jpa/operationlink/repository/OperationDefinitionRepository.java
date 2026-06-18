package com.worldline.wcs.base.jpa.operationlink.repository;

import com.worldline.wcs.base.jpa.operationlink.entity.OperationDefinition;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OperationDefinitionRepository extends JpaRepository<OperationDefinition, String> {
}
