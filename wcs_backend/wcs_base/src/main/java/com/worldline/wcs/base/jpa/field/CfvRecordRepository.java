package com.worldline.wcs.base.jpa.field;

import com.worldline.wcs.base.jpa.field.CfvRecord;
import java.util.Date;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CfvRecordRepository extends JpaRepository<CfvRecord, String>, JpaSpecificationExecutor<CfvRecord> {

    List<CfvRecord> findByCaseIdAndCfvUserIdOrderByVisitDateDesc(String caseId, String cfvUserId);

    boolean existsByCaseIdAndCfvUserIdAndVisitDateAndVisitType(
            String caseId,
            String cfvUserId,
            Date visitDate,
            String visitType);

    @Query("""
            select (count(r) > 0)
              from CfvRecord r
             where r.caseId = :caseId
               and r.cfvUserId = :cfvUserId
               and r.visitDate = :visitDate
               and ((r.visitType is null and :visitType is null) or r.visitType = :visitType)
               and r.cfvRecordId <> :cfvRecordId
            """)
    boolean existsDuplicateForUpdate(
            @Param("caseId") String caseId,
            @Param("cfvUserId") String cfvUserId,
            @Param("visitDate") Date visitDate,
            @Param("visitType") String visitType,
            @Param("cfvRecordId") String cfvRecordId);
}
