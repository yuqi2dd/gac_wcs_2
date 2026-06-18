package com.worldline.wcs.base.jpa.system;

import com.worldline.wcs.base.jpa.system.RolePosition;
import com.worldline.wcs.base.jpa.system.RolePositionId;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface RolePositionRepository extends JpaRepository<RolePosition, RolePositionId>, JpaSpecificationExecutor<RolePosition> {

    long countByRoleId(String roleId);

    long countByPositionId(String positionId);

    void deleteByPositionId(String positionId);

    List<RolePosition> findByPositionIdOrderByRoleId(String positionId);

    List<RolePosition> findByRoleIdIn(List<String> roleIds);
}
