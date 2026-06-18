package com.worldline.wcs.base.jpa.system.repository;

import com.worldline.wcs.base.jpa.system.entity.RolePosition;
import com.worldline.wcs.base.jpa.system.entity.RolePositionId;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RolePositionRepository extends JpaRepository<RolePosition, RolePositionId> {

    long countByRoleId(String roleId);

    long countByPositionId(String positionId);

    void deleteByPositionId(String positionId);

    List<RolePosition> findByPositionIdOrderByRoleId(String positionId);

    List<RolePosition> findByRoleIdIn(List<String> roleIds);
}
