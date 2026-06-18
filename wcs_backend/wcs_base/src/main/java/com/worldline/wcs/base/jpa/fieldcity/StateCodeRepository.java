package com.worldline.wcs.base.jpa.fieldcity;

import com.worldline.wcs.base.jpa.fieldcity.StateCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface StateCodeRepository extends JpaRepository<StateCode, String>, JpaSpecificationExecutor<StateCode> {
}
