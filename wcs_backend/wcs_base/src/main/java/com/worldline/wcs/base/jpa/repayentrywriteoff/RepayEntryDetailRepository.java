package com.worldline.wcs.base.jpa.repayentrywriteoff;

import com.worldline.wcs.base.jpa.repayentrywriteoff.RepayEntryDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface RepayEntryDetailRepository extends JpaRepository<RepayEntryDetail, String>, JpaSpecificationExecutor<RepayEntryDetail> {
    java.util.List<RepayEntryDetail> findByEntryIdIn(java.util.Collection<String> entryIds);
}
