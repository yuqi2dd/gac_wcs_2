package com.worldline.wcs.base.jpa.proc;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface WfProcInstRepository extends JpaRepository<WfProcInst, String>, JpaSpecificationExecutor<WfProcInst> {

    long countByCaseId(String caseId);

    Page<WfProcInst> findByCaseId(String caseId, Pageable pageable);

    /**
     * 查询指定流程定义下仍在途的案件 ID，用于延案列表禁选高亮。
     */
    @Query("select distinct w.caseId from WfProcInst w where w.procDefKey = :procDefKey and w.status = :status")
    List<String> findCaseIdsByProcDefKeyAndStatus(
            @Param("procDefKey") String procDefKey, @Param("status") String status);
}
