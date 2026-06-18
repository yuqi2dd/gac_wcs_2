package com.worldline.wcs.base.jpa.litiga;

import com.worldline.wcs.base.jpa.litiga.LitigaCourt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface LitigaCourtRepository extends JpaRepository<LitigaCourt, String>, JpaSpecificationExecutor<LitigaCourt> {
}
