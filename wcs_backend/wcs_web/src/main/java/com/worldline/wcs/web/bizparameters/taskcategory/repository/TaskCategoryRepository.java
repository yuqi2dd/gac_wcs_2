package com.worldline.wcs.web.bizparameters.taskcategory.repository;

import com.worldline.wcs.web.bizparameters.taskcategory.entity.TaskCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TaskCategoryRepository extends JpaRepository<TaskCategory, String>, JpaSpecificationExecutor<TaskCategory> {

    @Query(value = "select count(1) from TH_TASK_CATEGORY where trim(CASE_TYPE_ID) = trim(:caseTypeId)", nativeQuery = true)
    long countByCaseTypeIdTrimmed(@Param("caseTypeId") String caseTypeId);

    @Query(value = "select count(1) from TH_TASK_CATEGORY_POSITION where trim(TASK_CATEGORY_ID) = trim(:taskCategoryId)", nativeQuery = true)
    long countPositionMappingsByTaskCategoryIdTrimmed(@Param("taskCategoryId") String taskCategoryId);
}
