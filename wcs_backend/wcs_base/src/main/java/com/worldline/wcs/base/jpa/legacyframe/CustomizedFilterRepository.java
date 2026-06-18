package com.worldline.wcs.base.jpa.legacyframe;

import com.worldline.wcs.base.jpa.legacyframe.CustomizedFilter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CustomizedFilterRepository extends JpaRepository<CustomizedFilter, String>, JpaSpecificationExecutor<CustomizedFilter> {
}
