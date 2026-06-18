package com.worldline.wcs.base.jpa.appinfo;

import com.worldline.wcs.base.jpa.appinfo.AppTaskLine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AppTaskLineRepository extends JpaRepository<AppTaskLine, String>, JpaSpecificationExecutor<AppTaskLine> {
}
