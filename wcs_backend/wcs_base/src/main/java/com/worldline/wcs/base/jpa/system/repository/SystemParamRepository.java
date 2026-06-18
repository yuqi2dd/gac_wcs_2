package com.worldline.wcs.base.jpa.system.repository;

import com.worldline.wcs.base.jpa.system.entity.SystemParam;
import com.worldline.wcs.base.jpa.system.entity.SystemParamId;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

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
}
