package com.worldline.wcs.base.jpa.legacyframe;

import com.worldline.wcs.base.jpa.legacyframe.ActionMethod;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ActionMethodRepository extends JpaRepository<ActionMethod, String>, JpaSpecificationExecutor<ActionMethod> {
}
