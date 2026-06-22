package com.worldline.wcs.base.jpa.inforepairdata;

import com.worldline.wcs.base.jpa.inforepairdata.InfoRepairOutsoc;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface InfoRepairOutsocRepository extends JpaRepository<InfoRepairOutsoc, String>, JpaSpecificationExecutor<InfoRepairOutsoc> {

    java.util.List<InfoRepairOutsoc> findByCaseIdOrderByUpdateTimeDesc(String caseId);
}
