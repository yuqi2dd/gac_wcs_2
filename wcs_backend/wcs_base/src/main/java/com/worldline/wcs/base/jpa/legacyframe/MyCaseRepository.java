package com.worldline.wcs.base.jpa.legacyframe;

import com.worldline.wcs.base.jpa.legacyframe.MyCase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface MyCaseRepository extends JpaRepository<MyCase, String>, JpaSpecificationExecutor<MyCase> {
}
