package com.worldline.wcs.base.jpa.legacyframe;

import com.worldline.wcs.base.jpa.legacyframe.CutOver;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CutOverRepository extends JpaRepository<CutOver, String>, JpaSpecificationExecutor<CutOver> {
}
