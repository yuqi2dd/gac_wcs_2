package com.worldline.wcs.web.system.repository;

import com.worldline.wcs.web.system.entity.Role;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RoleRepository extends JpaRepository<Role, String> {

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
                r.ROLE_ID as roleId,
                r.ROLE_NAME as roleName,
                r.ROLE_DESC as roleDesc,
                r.ROLE_NAME_EN as roleNameEn,
                r.ROLE_DESC_EN as roleDescEn
            from SM_USER_POSITION up
            join SM_ROLE_POSITION rp on rp.POSITION_ID = up.POSITION_ID
            join SM_ROLE r on r.ROLE_ID = rp.ROLE_ID
            where trim(up.USER_ID) = trim(:userId)
            order by r.ROLE_ID
            """, nativeQuery = true)
    List<RoleView> findRolesByUser(@Param("userId") String userId);

    @Query(value = """
            select count(1)
            from SM_ROLE_MODEL rm
            where trim(rm.ROLE_ID) = trim(:roleId)
            """, nativeQuery = true)
    long countAssignedModels(@Param("roleId") String roleId);

    @Query(value = """
            select count(1)
            from SM_ROLE_POSITION rp
            where trim(rp.ROLE_ID) = trim(:roleId)
            """, nativeQuery = true)
    long countAssignedPositions(@Param("roleId") String roleId);
}
