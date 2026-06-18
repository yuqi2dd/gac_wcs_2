package com.worldline.wcs.base.jpa.cfvfee;

import com.worldline.wcs.base.jpa.cfvfee.CfvFeeApply;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CfvFeeApplyRepository extends JpaRepository<CfvFeeApply, String>, JpaSpecificationExecutor<CfvFeeApply> {
}
