package com.worldline.wcs.base.jpa.system;

import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SystemParamRepository extends JpaRepository<SystemParam, SystemParamId>, JpaSpecificationExecutor<SystemParam> {

    @Query("""
            select distinct p.id.orgId
            from SystemParam p
            where p.id.orgId is not null
            order by p.id.orgId
            """)
    List<String> findDistinctOrgIds();

    @Query("""
            select distinct p.id.taskTypeId
            from SystemParam p
            where p.id.taskTypeId is not null
            order by p.id.taskTypeId
            """)
    List<String> findDistinctTaskTypeIds();

    /**
     * 按 org/taskType 四维组合回退查找有效系统参数，优先级：精确匹配 &gt; org+ALL &gt; ALL+taskType &gt; ALL+ALL。
     */
    @Query("""
            select p from SystemParam p
             where p.isvalid = 'Y'
               and p.id.paramName = :paramName
               and (
                    (p.id.orgId = :orgId and p.id.taskTypeId = :taskTypeId)
                 or (p.id.orgId = :orgId and p.id.taskTypeId = 'ALL')
                 or (p.id.orgId = 'ALL' and p.id.taskTypeId = :taskTypeId)
                 or (p.id.orgId = 'ALL' and p.id.taskTypeId = 'ALL')
               )
             order by case
                 when p.id.orgId = :orgId and p.id.taskTypeId = :taskTypeId then 1
                 when p.id.orgId = :orgId and p.id.taskTypeId = 'ALL' then 2
                 when p.id.orgId = 'ALL' and p.id.taskTypeId = :taskTypeId then 3
                 else 4
             end
            """)
    List<SystemParam> findValidByNameWithFallback(
            @Param("paramName") String paramName,
            @Param("orgId") String orgId,
            @Param("taskTypeId") String taskTypeId,
            Pageable pageable);
}
