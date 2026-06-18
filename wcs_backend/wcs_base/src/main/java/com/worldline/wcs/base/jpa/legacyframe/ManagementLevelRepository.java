package com.worldline.wcs.base.jpa.legacyframe;

import com.worldline.wcs.base.jpa.legacyframe.ManagementLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ManagementLevelRepository extends JpaRepository<ManagementLevel, String>, JpaSpecificationExecutor<ManagementLevel> {
}
