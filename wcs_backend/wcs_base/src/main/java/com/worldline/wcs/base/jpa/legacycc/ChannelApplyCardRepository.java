package com.worldline.wcs.base.jpa.legacycc;

import com.worldline.wcs.base.jpa.legacycc.ChannelApplyCard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ChannelApplyCardRepository extends JpaRepository<ChannelApplyCard, Long>, JpaSpecificationExecutor<ChannelApplyCard> {
}
