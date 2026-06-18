package com.worldline.wcs.base.jpa.legacyframe;

import com.worldline.wcs.base.jpa.legacyframe.ChannelFilter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ChannelFilterRepository extends JpaRepository<ChannelFilter, String>, JpaSpecificationExecutor<ChannelFilter> {
}
