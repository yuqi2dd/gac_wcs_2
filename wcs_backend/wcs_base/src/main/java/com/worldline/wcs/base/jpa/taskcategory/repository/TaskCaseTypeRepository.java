package com.worldline.wcs.base.jpa.taskcategory.repository;

import com.worldline.wcs.base.jpa.taskcategory.entity.TaskCaseType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface TaskCaseTypeRepository extends JpaRepository<TaskCaseType, String>, JpaSpecificationExecutor<TaskCaseType> {
}
