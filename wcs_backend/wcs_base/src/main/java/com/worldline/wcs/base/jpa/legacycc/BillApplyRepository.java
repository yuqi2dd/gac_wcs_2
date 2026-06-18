package com.worldline.wcs.base.jpa.legacycc;

import com.worldline.wcs.base.jpa.legacycc.BillApply;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface BillApplyRepository extends JpaRepository<BillApply, String>, JpaSpecificationExecutor<BillApply> {
}
