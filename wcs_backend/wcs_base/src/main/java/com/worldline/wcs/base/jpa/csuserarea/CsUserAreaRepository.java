package com.worldline.wcs.base.jpa.csuserarea;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CsUserAreaRepository extends JpaRepository<CsUserArea, CsUserAreaId>, JpaSpecificationExecutor<CsUserArea> {

    @Query("""
            select c
            from CsUserArea c
            where (:userId is null or :userId = '' or c.id.userId like concat('%', :userId, '%'))
            """)
    Page<CsUserArea> query(@Param("userId") String userId, Pageable pageable);

    @Query("select distinct c.id.userId from CsUserArea c order by c.id.userId")
    List<String> findDistinctUserIds();

    boolean existsByIdAreaCodeAndIdTaskCategoryAndIdTypeAndIdOutsourceLitigaFlagAndIdPositionIdNot(
            String areaCode,
            String taskCategory,
            String type,
            String outsourceLitigaFlag,
            String positionId);

    boolean existsByIdAreaCodeAndIdUserIdAndIdTaskCategoryAndIdTypeAndIdPositionIdAndIdOutsourceLitigaFlag(
            String areaCode,
            String userId,
            String taskCategory,
            String type,
            String positionId,
            String outsourceLitigaFlag);

    Optional<CsUserArea> findFirstByIdUserIdAndIdAreaCodeAndIdTaskCategoryAndIdPositionIdAndIdTypeAndIdOutsourceLitigaFlag(
            String userId,
            String areaCode,
            String taskCategory,
            String positionId,
            String type,
            String outsourceLitigaFlag);

    List<CsUserArea> findByIdTypeAndIdOutsourceLitigaFlagAndIdAreaCodeAndIdTaskCategoryOrderByIdPositionId(
            String type,
            String outsourceLitigaFlag,
            String areaCode,
            String taskCategory);

    @Modifying
    @Query(
            value = """
                    update CT_CSUSER_AREA
                       set OD_DAYS_START = :odDaysStart,
                           OD_DAYS_END = :odDaysEnd
                     where USER_ID = :userId
                       and AREA_CODE = :areaCode
                       and TASK_CATEGORY = :taskCategory
                       and POSITION_ID = :positionId
                       and TYPE = :type
                       and OUTSOURCE_LITIGA_FLAG = :outsourceLitigaFlag
                    """,
            nativeQuery = true)
    int updateRange(
            @Param("userId") String userId,
            @Param("areaCode") String areaCode,
            @Param("taskCategory") String taskCategory,
            @Param("positionId") String positionId,
            @Param("type") String type,
            @Param("outsourceLitigaFlag") String outsourceLitigaFlag,
            @Param("odDaysStart") Integer odDaysStart,
            @Param("odDaysEnd") Integer odDaysEnd);
}
