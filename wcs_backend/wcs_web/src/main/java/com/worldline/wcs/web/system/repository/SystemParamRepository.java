package com.worldline.wcs.web.system.repository;

import com.worldline.wcs.web.system.entity.SystemParam;
import com.worldline.wcs.web.system.entity.SystemParamId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SystemParamRepository extends JpaRepository<SystemParam, SystemParamId> {
}
