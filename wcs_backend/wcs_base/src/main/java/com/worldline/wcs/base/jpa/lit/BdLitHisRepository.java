package com.worldline.wcs.base.jpa.lit;

import com.worldline.wcs.base.jpa.lit.BdLitHis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface BdLitHisRepository extends JpaRepository<BdLitHis, String>, JpaSpecificationExecutor<BdLitHis> {
}
