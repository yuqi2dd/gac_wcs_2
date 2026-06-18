package com.worldline.wcs.base.jpa.accounteventcode.repository;

import com.worldline.wcs.base.jpa.accounteventcode.entity.AccountEventCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AccountEventCodeRepository extends JpaRepository<AccountEventCode, String>, JpaSpecificationExecutor<AccountEventCode> {
}
