package com.worldline.wcs.base.jpa.cmsvalidate;

import com.worldline.wcs.base.jpa.cmsvalidate.CustomerValidate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CustomerValidateRepository extends JpaRepository<CustomerValidate, String>, JpaSpecificationExecutor<CustomerValidate> {
}
