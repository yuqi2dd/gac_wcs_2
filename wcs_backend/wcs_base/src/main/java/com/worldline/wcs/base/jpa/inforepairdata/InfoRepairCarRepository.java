package com.worldline.wcs.base.jpa.inforepairdata;

import com.worldline.wcs.base.jpa.inforepairdata.InfoRepairCar;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface InfoRepairCarRepository extends JpaRepository<InfoRepairCar, String>, JpaSpecificationExecutor<InfoRepairCar> {
}
