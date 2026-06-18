package com.worldline.wcs.base.jpa.appinfo;

import com.worldline.wcs.base.jpa.appinfo.AppSensitiveConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AppSensitiveConfigRepository extends JpaRepository<AppSensitiveConfig, String>, JpaSpecificationExecutor<AppSensitiveConfig> {
}
