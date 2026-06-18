package com.worldline.wcs.base.jpa.cms;

import com.worldline.wcs.base.jpa.cms.GacBpBank;
import com.worldline.wcs.base.jpa.cms.GacBpBankId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface GacBpBankRepository extends JpaRepository<GacBpBank, GacBpBankId>, JpaSpecificationExecutor<GacBpBank> {
}
