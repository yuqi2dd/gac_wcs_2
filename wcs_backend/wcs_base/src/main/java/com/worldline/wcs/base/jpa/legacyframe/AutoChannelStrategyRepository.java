package com.worldline.wcs.base.jpa.legacyframe;

import com.worldline.wcs.base.jpa.legacyframe.AutoChannelStrategy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AutoChannelStrategyRepository extends JpaRepository<AutoChannelStrategy, Integer>, JpaSpecificationExecutor<AutoChannelStrategy> {
}
