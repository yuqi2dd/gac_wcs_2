package com.worldline.wcs.base.jpa.legacycc;

import com.worldline.wcs.base.jpa.legacycc.ChannelApprovalInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ChannelApprovalInfoRepository extends JpaRepository<ChannelApprovalInfo, Long>, JpaSpecificationExecutor<ChannelApprovalInfo> {
}
