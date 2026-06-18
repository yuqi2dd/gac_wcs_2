package com.worldline.wcs.base.jpa.cms;

import com.worldline.wcs.base.jpa.cms.GacBpRole;
import com.worldline.wcs.base.jpa.cms.GacBpRoleId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface GacBpRoleRepository extends JpaRepository<GacBpRole, GacBpRoleId>, JpaSpecificationExecutor<GacBpRole> {
}
