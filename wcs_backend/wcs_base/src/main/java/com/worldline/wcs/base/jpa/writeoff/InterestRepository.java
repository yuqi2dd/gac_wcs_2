package com.worldline.wcs.base.jpa.writeoff;

import com.worldline.wcs.base.jpa.writeoff.Interest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface InterestRepository extends JpaRepository<Interest, String>, JpaSpecificationExecutor<Interest> {
    java.util.List<Interest> findByCaseIdOrderByWcsDateDesc(String caseId);
}
