package com.worldline.wcs.web.system.repository;

import com.worldline.wcs.web.system.entity.RoleModel;
import com.worldline.wcs.web.system.entity.RoleModelId;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleModelRepository extends JpaRepository<RoleModel, RoleModelId> {

    long countByRoleId(String roleId);

    long countByModelId(String modelId);

    void deleteByRoleId(String roleId);

    List<RoleModel> findByRoleIdOrderByModelId(String roleId);

    List<RoleModel> findByRoleIdIn(Collection<String> roleIds);
}
