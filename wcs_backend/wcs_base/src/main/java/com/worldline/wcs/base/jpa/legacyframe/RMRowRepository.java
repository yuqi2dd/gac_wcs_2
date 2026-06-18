package com.worldline.wcs.base.jpa.legacyframe;

import com.worldline.wcs.base.jpa.legacyframe.RMRow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface RMRowRepository extends JpaRepository<RMRow, String>, JpaSpecificationExecutor<RMRow> {
}
