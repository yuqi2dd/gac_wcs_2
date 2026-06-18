package com.worldline.wcs.base.jpa.legacyframe;

import com.worldline.wcs.base.jpa.legacyframe.ChannelBatch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ChannelBatchRepository extends JpaRepository<ChannelBatch, String>, JpaSpecificationExecutor<ChannelBatch> {
}
