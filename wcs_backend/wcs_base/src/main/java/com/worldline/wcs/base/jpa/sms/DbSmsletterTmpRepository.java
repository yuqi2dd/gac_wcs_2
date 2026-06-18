package com.worldline.wcs.base.jpa.sms;

import com.worldline.wcs.base.jpa.sms.DbSmsletterTmp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface DbSmsletterTmpRepository extends JpaRepository<DbSmsletterTmp, Long>, JpaSpecificationExecutor<DbSmsletterTmp> {
}
