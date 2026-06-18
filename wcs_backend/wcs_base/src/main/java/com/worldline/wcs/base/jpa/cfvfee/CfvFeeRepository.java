package com.worldline.wcs.base.jpa.cfvfee;

import com.worldline.wcs.base.jpa.cfvfee.CfvFee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CfvFeeRepository extends JpaRepository<CfvFee, String>, JpaSpecificationExecutor<CfvFee> {
}
