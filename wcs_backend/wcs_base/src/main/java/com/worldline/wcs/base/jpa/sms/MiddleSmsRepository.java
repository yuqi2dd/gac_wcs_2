package com.worldline.wcs.base.jpa.sms;

import com.worldline.wcs.base.jpa.sms.MiddleSms;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface MiddleSmsRepository extends JpaRepository<MiddleSms, Long>, JpaSpecificationExecutor<MiddleSms> {
}
