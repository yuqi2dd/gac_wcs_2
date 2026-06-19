package com.worldline.wcs.base.jpa.memo;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CaseMemoRepository extends JpaRepository<CaseMemo, String> {

    Optional<CaseMemo> findTopByCaseIdOrderByCreateTimeDesc(String caseId);
}
