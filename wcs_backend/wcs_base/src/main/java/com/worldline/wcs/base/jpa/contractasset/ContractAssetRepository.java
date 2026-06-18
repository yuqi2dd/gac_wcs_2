package com.worldline.wcs.base.jpa.contractasset;

import com.worldline.wcs.base.jpa.contractasset.ContractAsset;
import com.worldline.wcs.base.jpa.contractasset.ContractAssetId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ContractAssetRepository extends JpaRepository<ContractAsset, ContractAssetId>, JpaSpecificationExecutor<ContractAsset> {
}
