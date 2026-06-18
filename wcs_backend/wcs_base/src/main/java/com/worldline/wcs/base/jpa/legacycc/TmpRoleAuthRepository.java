package com.worldline.wcs.base.jpa.legacycc;

import com.worldline.wcs.base.jpa.legacycc.TmpRoleAuth;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface TmpRoleAuthRepository extends JpaRepository<TmpRoleAuth, String>, JpaSpecificationExecutor<TmpRoleAuth> {
}
