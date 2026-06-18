package com.worldline.wcs.base.jpa.legacycc;

import com.worldline.wcs.base.jpa.legacycc.CustomerBasic;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CustomerBasicRepository extends JpaRepository<CustomerBasic, String>, JpaSpecificationExecutor<CustomerBasic> {
}
