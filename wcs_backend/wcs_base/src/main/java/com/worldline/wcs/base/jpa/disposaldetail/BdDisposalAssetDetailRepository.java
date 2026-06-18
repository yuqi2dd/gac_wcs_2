package com.worldline.wcs.base.jpa.disposaldetail;

import com.worldline.wcs.base.jpa.disposaldetail.BdDisposalAssetDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface BdDisposalAssetDetailRepository extends JpaRepository<BdDisposalAssetDetail, String>, JpaSpecificationExecutor<BdDisposalAssetDetail> {
}
