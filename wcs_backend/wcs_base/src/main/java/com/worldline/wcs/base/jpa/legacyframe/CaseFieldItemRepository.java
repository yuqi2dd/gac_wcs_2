package com.worldline.wcs.base.jpa.legacyframe;

import com.worldline.wcs.base.jpa.legacyframe.CaseFieldItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CaseFieldItemRepository extends JpaRepository<CaseFieldItem, String>, JpaSpecificationExecutor<CaseFieldItem> {
}
