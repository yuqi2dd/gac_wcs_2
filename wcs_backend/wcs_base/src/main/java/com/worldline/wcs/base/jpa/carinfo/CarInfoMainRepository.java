package com.worldline.wcs.base.jpa.carinfo;

import com.worldline.wcs.base.jpa.carinfo.CarInfoMain;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CarInfoMainRepository extends JpaRepository<CarInfoMain, String>, JpaSpecificationExecutor<CarInfoMain> {
    Optional<CarInfoMain> findFirstByCaseId(String caseId);
}
