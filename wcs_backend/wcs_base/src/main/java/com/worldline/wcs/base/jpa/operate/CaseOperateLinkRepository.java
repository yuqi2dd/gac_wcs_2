package com.worldline.wcs.base.jpa.operate;

import com.worldline.wcs.base.jpa.operate.CaseOperateLink;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CaseOperateLinkRepository extends JpaRepository<CaseOperateLink, String>, JpaSpecificationExecutor<CaseOperateLink> {
}
