package net.atos.wcs.entity.contractAsset;

import java.math.BigDecimal;

public class ContractAssetId {
	private BigDecimal contractId;
    public BigDecimal getContractId() {
		return contractId;
	}
	public void setContractId(BigDecimal contractId) {
		this.contractId = contractId;
	}
	public BigDecimal getAssetId() {
		return assetId;
	}
	public void setAssetId(BigDecimal assetId) {
		this.assetId = assetId;
	}
	private BigDecimal assetId;
}
