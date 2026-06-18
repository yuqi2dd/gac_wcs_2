package com.worldline.wcs.base.jpa.taskcategory.repository;

import com.worldline.wcs.base.jpa.taskcategory.entity.TaskCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TaskCategoryRepository extends JpaRepository<TaskCategory, String>, JpaSpecificationExecutor<TaskCategory> {

    @Query("""
            select count(tc)
            from TaskCategory tc
            where tc.caseTypeId = :caseTypeId
            """)
    long countByCaseTypeIdTrimmed(@Param("caseTypeId") String caseTypeId);

    @Query("""
            select count(tcp)
            from TaskCategoryPosition tcp
            where tcp.taskCategoryId = :taskCategoryId
            """)
    long countPositionMappingsByTaskCategoryIdTrimmed(@Param("taskCategoryId") String taskCategoryId);
}
