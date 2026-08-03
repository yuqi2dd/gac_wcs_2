package com.worldline.wcs.base.jpa.agentrate;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * 外包公司基础信息仓库：费率可用公司查询、岗位唯一性校验等。
 */
public interface AgentInfoRepository extends JpaRepository<AgentInfo, String>, JpaSpecificationExecutor<AgentInfo> {

    /**
     * 查询尚未配置费率的外包公司，供费率新增下拉使用。
     */
    @Query("""
            select info
            from AgentInfo info
            where not exists (
                select 1
                from AgentRate rate
                where rate.agentId = info.agentId
            )
            order by info.agentId
            """)
    List<AgentInfo> findAvailableForRate();

    /**
     * 按外包岗位查询已绑定公司；用于岗位唯一性校验。
     */
    List<AgentInfo> findByPositionId(String positionId);

    /**
     * 编辑场景下排除当前公司，检查岗位是否被其他公司占用。
     */
    @Query("""
            select info
            from AgentInfo info
            where info.positionId = :positionId
              and info.agentId <> :agentId
            """)
    List<AgentInfo> findByPositionIdAndAgentIdNot(
            @Param("positionId") String positionId,
            @Param("agentId") String agentId);

    /**
     * 按外包公司名称模糊匹配，返回公司 ID 列表。
     */
    @Query("""
            select info.agentId
            from AgentInfo info
            where lower(info.agentName) like lower(concat('%', :name, '%'))
            """)
    List<String> findAgentIdsByNameLike(@Param("name") String name);
}
