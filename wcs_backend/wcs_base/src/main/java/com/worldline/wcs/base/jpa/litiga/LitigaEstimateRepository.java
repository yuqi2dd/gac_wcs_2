package com.worldline.wcs.base.jpa.litiga;

import com.worldline.wcs.base.jpa.litiga.LitigaEstimate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface LitigaEstimateRepository extends JpaRepository<LitigaEstimate, String>, JpaSpecificationExecutor<LitigaEstimate> {
}
