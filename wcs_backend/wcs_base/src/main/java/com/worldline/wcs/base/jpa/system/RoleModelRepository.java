package com.worldline.wcs.base.jpa.system;

import com.worldline.wcs.base.jpa.system.RoleModel;
import com.worldline.wcs.base.jpa.system.RoleModelId;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface RoleModelRepository extends JpaRepository<RoleModel, RoleModelId>, JpaSpecificationExecutor<RoleModel> {

    long countByRoleId(String roleId);

    long countByModelId(String modelId);

    void deleteByRoleId(String roleId);

    List<RoleModel> findByRoleIdOrderByModelId(String roleId);

    List<RoleModel> findByRoleIdIn(Collection<String> roleIds);
}
