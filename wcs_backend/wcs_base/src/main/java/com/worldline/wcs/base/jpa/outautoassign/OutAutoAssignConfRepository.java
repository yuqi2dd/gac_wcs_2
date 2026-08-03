package com.worldline.wcs.base.jpa.outautoassign;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * 外包自动派案规则主表访问。
 */
public interface OutAutoAssignConfRepository
        extends JpaRepository<OutAutoAssignConf, String>, JpaSpecificationExecutor<OutAutoAssignConf> {

    /**
     * 取规则主键序列下一值。
     *
     * @return 规则编号字符串
     */
    @Query(value = "select to_char(seq_auto_assign_rule.nextval) from dual", nativeQuery = true)
    String nextId();

    /**
     * 新增场景：统计与指定逾期区间重叠且状态有效的规则数量。
     *
     * @param overdueDdStart 逾期天数始
     * @param overdueDdEnd 逾期天数止
     * @return 重叠规则数
     */
    @Query(
            value =
                    """
                    SELECT COUNT(*) FROM PM_OUT_AUTOASSIGN_CONF
                    WHERE STATUS = '1'
                      AND ((OVERDUE_DD_START <= :overdueDdStart AND OVERDUE_DD_END >= :overdueDdStart)
                        OR (OVERDUE_DD_START <= :overdueDdEnd AND OVERDUE_DD_END >= :overdueDdEnd)
                        OR (OVERDUE_DD_START >= :overdueDdStart AND OVERDUE_DD_END <= :overdueDdEnd))
                    """,
            nativeQuery = true)
    long countActiveOverlap(
            @Param("overdueDdStart") Integer overdueDdStart, @Param("overdueDdEnd") Integer overdueDdEnd);

    /**
     * 编辑场景：统计与指定逾期区间重叠且状态有效的规则数量，排除当前规则自身。
     *
     * @param id 当前规则编号
     * @param overdueDdStart 逾期天数始
     * @param overdueDdEnd 逾期天数止
     * @return 重叠规则数
     */
    @Query(
            value =
                    """
                    SELECT COUNT(*) FROM PM_OUT_AUTOASSIGN_CONF
                    WHERE STATUS = '1'
                      AND ID != :id
                      AND ((OVERDUE_DD_START <= :overdueDdStart AND OVERDUE_DD_END >= :overdueDdStart)
                        OR (OVERDUE_DD_START <= :overdueDdEnd AND OVERDUE_DD_END >= :overdueDdEnd)
                        OR (OVERDUE_DD_START >= :overdueDdStart AND OVERDUE_DD_END <= :overdueDdEnd))
                    """,
            nativeQuery = true)
    long countActiveOverlapExcludingId(
            @Param("id") String id,
            @Param("overdueDdStart") Integer overdueDdStart,
            @Param("overdueDdEnd") Integer overdueDdEnd);
}
