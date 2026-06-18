package com.worldline.wcs.base.jpa.cases;

import com.worldline.wcs.base.jpa.cases.TmpSatisfyCase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface TmpSatisfyCaseRepository extends JpaRepository<TmpSatisfyCase, String>, JpaSpecificationExecutor<TmpSatisfyCase> {
}
