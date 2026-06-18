package com.worldline.wcs.base.jpa.legacyframe;

import com.worldline.wcs.base.jpa.legacyframe.AutoCollection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AutoCollectionRepository extends JpaRepository<AutoCollection, String>, JpaSpecificationExecutor<AutoCollection> {
}
