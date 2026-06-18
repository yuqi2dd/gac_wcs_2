package com.worldline.wcs.base.jpa.legacyframe;

import com.worldline.wcs.base.jpa.legacyframe.PositionTaskType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface PositionTaskTypeRepository extends JpaRepository<PositionTaskType, PositionTaskTypeId>, JpaSpecificationExecutor<PositionTaskType> {
}
