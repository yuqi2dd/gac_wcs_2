package com.worldline.wcs.base.jpa.legacycc;

import com.worldline.wcs.base.jpa.legacycc.ActionHxcz;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ActionHxczRepository extends JpaRepository<ActionHxcz, String>, JpaSpecificationExecutor<ActionHxcz> {
}
