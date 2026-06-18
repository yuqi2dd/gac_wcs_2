package com.worldline.wcs.base.jpa.disposal;

import com.worldline.wcs.base.jpa.disposal.BdDisposalAssetType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface BdDisposalAssetTypeRepository extends JpaRepository<BdDisposalAssetType, String>, JpaSpecificationExecutor<BdDisposalAssetType> {
}
