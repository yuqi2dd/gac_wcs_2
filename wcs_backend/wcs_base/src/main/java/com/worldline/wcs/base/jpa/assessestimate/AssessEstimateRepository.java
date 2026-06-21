package com.worldline.wcs.base.jpa.assessestimate;

import com.worldline.wcs.base.jpa.assessestimate.AssessEstimate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AssessEstimateRepository extends JpaRepository<AssessEstimate, String>, JpaSpecificationExecutor<AssessEstimate> {
    List<AssessEstimate> findByCaseIdOrderByEstimateDateDescAddTimeDesc(String caseId);
}
