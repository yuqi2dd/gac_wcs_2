package com.worldline.wcs.base.jpa.legacyframe;

import com.worldline.wcs.base.jpa.legacyframe.CustomActionRemind;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CustomActionRemindRepository extends JpaRepository<CustomActionRemind, String>, JpaSpecificationExecutor<CustomActionRemind> {
}
