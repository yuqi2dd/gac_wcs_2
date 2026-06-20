package com.worldline.wcs.base.jpa.entrustment;

import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CaseEntrustmentRepository extends JpaRepository<CaseEntrustment, String>, JpaSpecificationExecutor<CaseEntrustment> {

    List<CaseEntrustment> findByRuTaskInOrderByEntrustmentDateDesc(Collection<String> ruTaskIds);

    List<CaseEntrustment> findByRuTaskInAndValidOrderByEntrustmentDateDesc(Collection<String> ruTaskIds, String valid);
}
