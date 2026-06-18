package com.worldline.wcs.base.jpa.legacycc;

import com.worldline.wcs.base.jpa.legacycc.ChannelApplyInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ChannelApplyInfoRepository extends JpaRepository<ChannelApplyInfo, Long>, JpaSpecificationExecutor<ChannelApplyInfo> {
}
