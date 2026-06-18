package com.worldline.wcs.base.jpa.cmsdatamigra;

import com.worldline.wcs.base.jpa.cmsdatamigra.CollectionFollowupDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CollectionFollowupDetailRepository extends JpaRepository<CollectionFollowupDetail, String>, JpaSpecificationExecutor<CollectionFollowupDetail> {
}
