package com.worldline.wcs.base.jpa.legacycc;

import com.worldline.wcs.base.jpa.legacycc.ChannelLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ChannelLogRepository extends JpaRepository<ChannelLog, Long>, JpaSpecificationExecutor<ChannelLog> {
}
