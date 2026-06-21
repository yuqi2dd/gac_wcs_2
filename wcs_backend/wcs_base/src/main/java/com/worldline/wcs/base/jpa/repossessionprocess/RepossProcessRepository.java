package com.worldline.wcs.base.jpa.repossessionprocess;

import com.worldline.wcs.base.jpa.repossessionprocess.RepossProcess;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface RepossProcessRepository extends JpaRepository<RepossProcess, String>, JpaSpecificationExecutor<RepossProcess> {
    Optional<RepossProcess> findFirstByCaseId(String caseId);
}
