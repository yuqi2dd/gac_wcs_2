package com.worldline.wcs.base.jpa.litiga;

import com.worldline.wcs.base.jpa.litiga.LitigaCaseHs;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface LitigaCaseHsRepository extends JpaRepository<LitigaCaseHs, String>, JpaSpecificationExecutor<LitigaCaseHs> {
}
