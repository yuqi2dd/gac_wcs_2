package com.worldline.wcs.base.jpa.litiga;

import com.worldline.wcs.base.jpa.litiga.LitigaCase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface LitigaCaseRepository extends JpaRepository<LitigaCase, String>, JpaSpecificationExecutor<LitigaCase> {
}
