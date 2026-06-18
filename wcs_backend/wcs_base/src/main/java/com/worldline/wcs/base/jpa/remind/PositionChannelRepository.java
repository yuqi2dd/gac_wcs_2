package com.worldline.wcs.base.jpa.remind;

import com.worldline.wcs.base.jpa.remind.PositionChannel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface PositionChannelRepository extends JpaRepository<PositionChannel, String>, JpaSpecificationExecutor<PositionChannel> {
}
