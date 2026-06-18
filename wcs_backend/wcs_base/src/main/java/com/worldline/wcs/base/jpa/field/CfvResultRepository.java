package com.worldline.wcs.base.jpa.field;

import com.worldline.wcs.base.jpa.field.CfvResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CfvResultRepository extends JpaRepository<CfvResult, String>, JpaSpecificationExecutor<CfvResult> {
}
