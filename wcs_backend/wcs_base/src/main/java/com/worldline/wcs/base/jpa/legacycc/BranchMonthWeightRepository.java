package com.worldline.wcs.base.jpa.legacycc;

import com.worldline.wcs.base.jpa.legacycc.BranchMonthWeight;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface BranchMonthWeightRepository extends JpaRepository<BranchMonthWeight, String>, JpaSpecificationExecutor<BranchMonthWeight> {
}
