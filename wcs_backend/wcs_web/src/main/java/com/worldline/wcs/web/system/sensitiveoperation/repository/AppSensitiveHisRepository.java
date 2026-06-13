package com.worldline.wcs.web.system.sensitiveoperation.repository;

import com.worldline.wcs.web.system.sensitiveoperation.entity.AppSensitiveHis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AppSensitiveHisRepository extends JpaRepository<AppSensitiveHis, String>, JpaSpecificationExecutor<AppSensitiveHis> {
}
