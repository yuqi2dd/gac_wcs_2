package com.worldline.wcs.web.bizparameters.operationlink.repository;

import com.worldline.wcs.web.bizparameters.operationlink.entity.OperationLink;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OperationLinkRepository extends JpaRepository<OperationLink, String>, JpaSpecificationExecutor<OperationLink> {

    @Query("""
            select count(l)
            from OperationLink l
            where l.type = :type
              and l.isSme = :isSme
              and l.operateCode = :operateCode
              and ((:caseTypeId is null and l.caseTypeId is null) or l.caseTypeId = :caseTypeId)
              and ((:taskCategoryId is null and l.taskCategoryId is null) or l.taskCategoryId = :taskCategoryId)
              and ((:position is null and l.position is null) or l.position = :position)
            """)
    long countSameConfiguration(
            @Param("type") String type,
            @Param("isSme") String isSme,
            @Param("operateCode") String operateCode,
            @Param("caseTypeId") String caseTypeId,
            @Param("taskCategoryId") String taskCategoryId,
            @Param("position") String position);
}
