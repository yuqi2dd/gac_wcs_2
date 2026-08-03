package com.worldline.wcs.base.jpa.outautoassign;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * 外包自动派案规则 OCA 子表访问。
 */
public interface OutAutoAssignOcaRepository
        extends JpaRepository<OutAutoAssignOca, OutAutoAssignOcaId>, JpaSpecificationExecutor<OutAutoAssignOca> {

    /**
     * 查询规则下全部 OCA 明细，并关联外包公司名称。
     *
     * @param ruleId 规则编号
     * @return 行投影：RULE_ID, AGENT_ID, POSITION_ID, AGENT_NAME, WEIGHT
     */
    @Query(
            value =
                    """
                    SELECT o.RULE_ID, o.AGENT_ID, o.POSITION_ID, a.AGENT_NAME, o.WEIGHT
                    FROM PM_OUT_AUTOASSIGN_OCA o, BD_AGENT_INFOMATION a
                    WHERE o.AGENT_ID = a.AGENT_ID
                      AND o.POSITION_ID = a.POSITION_ID
                      AND o.RULE_ID = :ruleId
                    ORDER BY o.AGENT_ID, o.POSITION_ID
                    """,
            nativeQuery = true)
    List<Object[]> findOcaRowsByRuleId(@Param("ruleId") String ruleId);

    /**
     * 查询可新增到当前规则的外包公司岗位：合作中正常派案，且尚未配置到该规则。
     *
     * @param ruleId 规则编号
     * @return 行投影：AGENT_ID, AGENT_NAME, POSITION_ID
     */
    @Query(
            value =
                    """
                    SELECT AGENT_ID, AGENT_NAME, POSITION_ID
                    FROM BD_AGENT_INFOMATION
                    WHERE PARTNER_SHIP = '合作中正常派案'
                      AND (AGENT_ID, POSITION_ID) NOT IN (
                          SELECT AGENT_ID, POSITION_ID FROM PM_OUT_AUTOASSIGN_OCA WHERE RULE_ID = :ruleId
                      )
                    ORDER BY AGENT_ID, POSITION_ID
                    """,
            nativeQuery = true)
    List<Object[]> findAvailableAgentsForRule(@Param("ruleId") String ruleId);

    /**
     * 删除规则下全部 OCA 明细。
     *
     * @param ruleId 规则编号
     * @return 删除行数
     */
    @Modifying
    @Query("delete from OutAutoAssignOca o where o.ruleId = :ruleId")
    int deleteByRuleId(@Param("ruleId") String ruleId);
}
