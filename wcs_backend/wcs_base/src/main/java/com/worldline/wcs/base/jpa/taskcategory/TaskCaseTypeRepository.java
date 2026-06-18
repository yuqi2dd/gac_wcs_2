package com.worldline.wcs.base.jpa.taskcategory;

import com.worldline.wcs.base.jpa.taskcategory.TaskCaseType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface TaskCaseTypeRepository extends JpaRepository<TaskCaseType, String>, JpaSpecificationExecutor<TaskCaseType> {
}
