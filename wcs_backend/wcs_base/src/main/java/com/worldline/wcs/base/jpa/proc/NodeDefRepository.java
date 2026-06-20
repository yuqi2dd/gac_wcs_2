package com.worldline.wcs.base.jpa.proc;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface NodeDefRepository extends JpaRepository<NodeDef, String>, JpaSpecificationExecutor<NodeDef> {
    List<NodeDef> findByProcDefInOrderByProcDefAscNodeSortAsc(Collection<String> procDefKeys);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update NodeDef n set n.nodePrivilege = :nodePrivilege where n.nodeDefKey = :nodeDefKey")
    int updateNodePrivilegeByNodeDefKey(
            @Param("nodeDefKey") String nodeDefKey,
            @Param("nodePrivilege") String nodePrivilege);
}
