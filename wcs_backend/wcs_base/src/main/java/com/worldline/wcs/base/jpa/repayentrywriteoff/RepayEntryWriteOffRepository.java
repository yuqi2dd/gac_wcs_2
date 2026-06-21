package com.worldline.wcs.base.jpa.repayentrywriteoff;

import com.worldline.wcs.base.jpa.repayentrywriteoff.RepayEntryWriteOff;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface RepayEntryWriteOffRepository extends JpaRepository<RepayEntryWriteOff, String>, JpaSpecificationExecutor<RepayEntryWriteOff> {
    java.util.List<RepayEntryWriteOff> findByCaseIdOrderByEntryTimeDesc(String caseId);
}
