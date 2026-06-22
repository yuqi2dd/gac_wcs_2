package com.worldline.wcs.base.jpa.inforepairdata;

import com.worldline.wcs.base.jpa.inforepairdata.InfoRepairAddress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface InfoRepairAddressRepository extends JpaRepository<InfoRepairAddress, String>, JpaSpecificationExecutor<InfoRepairAddress> {

    java.util.List<InfoRepairAddress> findByCaseIdOrderByUpdateTimeDesc(String caseId);
}
