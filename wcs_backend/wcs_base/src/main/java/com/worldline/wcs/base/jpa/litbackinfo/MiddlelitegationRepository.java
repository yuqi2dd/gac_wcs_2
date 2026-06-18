package com.worldline.wcs.base.jpa.litbackinfo;

import com.worldline.wcs.base.jpa.litbackinfo.Middlelitegation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface MiddlelitegationRepository extends JpaRepository<Middlelitegation, MiddlelitegationId>, JpaSpecificationExecutor<Middlelitegation> {
}
