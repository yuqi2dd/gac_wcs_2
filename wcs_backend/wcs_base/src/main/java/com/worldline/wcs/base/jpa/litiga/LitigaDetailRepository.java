package com.worldline.wcs.base.jpa.litiga;

import com.worldline.wcs.base.jpa.litiga.LitigaDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface LitigaDetailRepository extends JpaRepository<LitigaDetail, String>, JpaSpecificationExecutor<LitigaDetail> {
}
