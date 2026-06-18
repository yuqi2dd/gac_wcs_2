package com.worldline.wcs.base.jpa.agentrate;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

public interface AgentInfoRepository extends JpaRepository<AgentInfo, String>, JpaSpecificationExecutor<AgentInfo> {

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
}
