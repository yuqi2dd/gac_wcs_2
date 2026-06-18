package com.worldline.wcs.base.jpa.legacyframe;

import com.worldline.wcs.base.jpa.legacyframe.ModelExclusion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ModelExclusionRepository extends JpaRepository<ModelExclusion, ModelExclusionId>, JpaSpecificationExecutor<ModelExclusion> {
}
