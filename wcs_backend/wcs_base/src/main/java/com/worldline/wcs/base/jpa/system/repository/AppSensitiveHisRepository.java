package com.worldline.wcs.base.jpa.system.repository;

import com.worldline.wcs.base.jpa.system.entity.AppSensitiveHis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AppSensitiveHisRepository extends JpaRepository<AppSensitiveHis, String>, JpaSpecificationExecutor<AppSensitiveHis> {
}
