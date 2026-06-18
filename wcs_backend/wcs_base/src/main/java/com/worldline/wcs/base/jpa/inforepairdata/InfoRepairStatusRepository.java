package com.worldline.wcs.base.jpa.inforepairdata;

import com.worldline.wcs.base.jpa.inforepairdata.InfoRepairStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface InfoRepairStatusRepository extends JpaRepository<InfoRepairStatus, String>, JpaSpecificationExecutor<InfoRepairStatus> {
}
