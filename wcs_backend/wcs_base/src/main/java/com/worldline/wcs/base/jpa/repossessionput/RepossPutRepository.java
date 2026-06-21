package com.worldline.wcs.base.jpa.repossessionput;

import com.worldline.wcs.base.jpa.repossessionput.RepossPut;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface RepossPutRepository extends JpaRepository<RepossPut, String>, JpaSpecificationExecutor<RepossPut> {
    Optional<RepossPut> findFirstByCaseId(String caseId);
}
