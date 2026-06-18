package com.worldline.wcs.base.jpa.mandatorycoll;

import com.worldline.wcs.base.jpa.mandatorycoll.BdMandatoryOp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface BdMandatoryOpRepository extends JpaRepository<BdMandatoryOp, String>, JpaSpecificationExecutor<BdMandatoryOp> {
}
