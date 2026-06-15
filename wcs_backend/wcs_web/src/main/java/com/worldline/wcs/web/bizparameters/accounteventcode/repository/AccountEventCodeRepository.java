package com.worldline.wcs.web.bizparameters.accounteventcode.repository;

import com.worldline.wcs.web.bizparameters.accounteventcode.entity.AccountEventCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AccountEventCodeRepository extends JpaRepository<AccountEventCode, String>, JpaSpecificationExecutor<AccountEventCode> {
}
