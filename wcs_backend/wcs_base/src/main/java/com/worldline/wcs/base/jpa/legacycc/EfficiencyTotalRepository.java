package com.worldline.wcs.base.jpa.legacycc;

import com.worldline.wcs.base.jpa.legacycc.EfficiencyTotal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface EfficiencyTotalRepository extends JpaRepository<EfficiencyTotal, Integer>, JpaSpecificationExecutor<EfficiencyTotal> {
}
