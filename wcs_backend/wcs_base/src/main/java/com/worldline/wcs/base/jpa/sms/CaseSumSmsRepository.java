package com.worldline.wcs.base.jpa.sms;

import com.worldline.wcs.base.jpa.sms.CaseSumSms;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CaseSumSmsRepository extends JpaRepository<CaseSumSms, String>, JpaSpecificationExecutor<CaseSumSms> {
}
