package com.worldline.wcs.base.jpa.system;

import com.worldline.wcs.base.jpa.system.AppSensitiveHis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AppSensitiveHisRepository extends JpaRepository<AppSensitiveHis, String>, JpaSpecificationExecutor<AppSensitiveHis> {
}
