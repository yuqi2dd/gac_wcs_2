package com.worldline.wcs.base.jpa.system;

import com.worldline.wcs.base.jpa.system.Role;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface RoleRepository extends JpaRepository<Role, String>, JpaSpecificationExecutor<Role> {

    @Query("""
            select r from Role r
            where (:roleId is null or :roleId = '' or r.roleId like concat('%', :roleId, '%'))
              and (:roleName is null or :roleName = '' or r.roleName like concat('%', :roleName, '%'))
            """)
    Page<Role> query(
            @Param("roleId") String roleId,
            @Param("roleName") String roleName,
            Pageable pageable);

    @Query(value = """
            select distinct
                r.roleId as roleId,
                r.roleName as roleName,
                r.roleDesc as roleDesc,
                r.roleNameEn as roleNameEn,
                r.roleDescEn as roleDescEn
            from UserPosition up
            join RolePosition rp on rp.positionId = up.positionId
            join Role r on r.roleId = rp.roleId
            where up.userId = :userId
            order by r.roleId
            """)
    List<RoleView> findRolesByUser(@Param("userId") String userId);
}
