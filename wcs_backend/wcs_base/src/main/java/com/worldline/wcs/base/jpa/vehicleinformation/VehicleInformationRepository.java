package com.worldline.wcs.base.jpa.vehicleinformation;

import com.worldline.wcs.base.jpa.vehicleinformation.VehicleInformation;
import java.math.BigDecimal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface VehicleInformationRepository extends JpaRepository<VehicleInformation, BigDecimal>, JpaSpecificationExecutor<VehicleInformation> {
}
