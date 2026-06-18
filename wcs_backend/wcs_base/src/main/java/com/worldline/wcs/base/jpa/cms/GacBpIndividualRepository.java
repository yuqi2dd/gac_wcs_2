package com.worldline.wcs.base.jpa.cms;

import com.worldline.wcs.base.jpa.cms.GacBpIndividual;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface GacBpIndividualRepository extends JpaRepository<GacBpIndividual, Long>, JpaSpecificationExecutor<GacBpIndividual> {
}
