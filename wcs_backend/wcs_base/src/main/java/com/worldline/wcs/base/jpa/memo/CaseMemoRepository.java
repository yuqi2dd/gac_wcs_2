package com.worldline.wcs.base.jpa.memo;

import com.worldline.wcs.base.jpa.memo.CaseMemo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CaseMemoRepository extends JpaRepository<CaseMemo, String>, JpaSpecificationExecutor<CaseMemo> {
}
