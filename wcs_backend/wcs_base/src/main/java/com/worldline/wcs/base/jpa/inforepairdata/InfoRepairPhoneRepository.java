package com.worldline.wcs.base.jpa.inforepairdata;

import com.worldline.wcs.base.jpa.inforepairdata.InfoRepairPhone;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface InfoRepairPhoneRepository extends JpaRepository<InfoRepairPhone, String>, JpaSpecificationExecutor<InfoRepairPhone> {

    java.util.List<InfoRepairPhone> findByCaseIdOrderByUpdateTimeDesc(String caseId);
}
