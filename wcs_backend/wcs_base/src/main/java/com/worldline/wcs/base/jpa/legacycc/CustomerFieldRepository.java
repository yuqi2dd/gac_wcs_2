package com.worldline.wcs.base.jpa.legacycc;

import com.worldline.wcs.base.jpa.legacycc.CustomerField;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CustomerFieldRepository extends JpaRepository<CustomerField, CustomerFieldId>, JpaSpecificationExecutor<CustomerField> {
}
