package com.worldline.wcs.base.jpa.legacycc;

import com.worldline.wcs.base.jpa.legacycc.TmpTaskTypeAuth;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface TmpTaskTypeAuthRepository extends JpaRepository<TmpTaskTypeAuth, String>, JpaSpecificationExecutor<TmpTaskTypeAuth> {
}
