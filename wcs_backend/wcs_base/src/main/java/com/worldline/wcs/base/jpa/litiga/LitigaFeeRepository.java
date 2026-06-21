package com.worldline.wcs.base.jpa.litiga;

import com.worldline.wcs.base.jpa.litiga.LitigaFee;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface LitigaFeeRepository extends JpaRepository<LitigaFee, String>, JpaSpecificationExecutor<LitigaFee> {
    List<LitigaFee> findByCaseIdOrderByEnterTimeAscFeeIdAsc(String caseId);
}
