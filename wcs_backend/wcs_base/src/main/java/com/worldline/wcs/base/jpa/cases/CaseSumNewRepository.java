package com.worldline.wcs.base.jpa.cases;

import com.worldline.wcs.base.jpa.cases.CaseSumNew;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CaseSumNewRepository extends JpaRepository<CaseSumNew, String>, JpaSpecificationExecutor<CaseSumNew> {
}
