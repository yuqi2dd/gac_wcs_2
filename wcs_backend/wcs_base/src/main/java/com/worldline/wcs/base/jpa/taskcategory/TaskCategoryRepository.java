package com.worldline.wcs.base.jpa.taskcategory;

import com.worldline.wcs.base.jpa.taskcategory.TaskCategory;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TaskCategoryRepository extends JpaRepository<TaskCategory, String>, JpaSpecificationExecutor<TaskCategory> {

    List<TaskCategory> findByCaseTypeIdNotOrderByTaskCategoryNameCnDesc(String caseTypeId);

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
