package com.worldline.wcs.base.jpa.legacyframe;

import com.worldline.wcs.base.jpa.legacyframe.TmplExptAuth;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface TmplExptAuthRepository extends JpaRepository<TmplExptAuth, TmplExptAuthId>, JpaSpecificationExecutor<TmplExptAuth> {
}
