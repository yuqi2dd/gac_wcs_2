package com.worldline.wcs.base.jpa.legacycc;

import com.worldline.wcs.base.jpa.legacycc.CalcAssignWeight;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CalcAssignWeightRepository extends JpaRepository<CalcAssignWeight, CalcAssignWeightId>, JpaSpecificationExecutor<CalcAssignWeight> {
}
