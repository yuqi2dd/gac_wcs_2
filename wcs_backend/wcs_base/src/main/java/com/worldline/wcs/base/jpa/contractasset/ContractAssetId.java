package com.worldline.wcs.base.jpa.contractasset;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;

public class ContractAssetId implements Serializable {

    private BigDecimal contractId;
    private BigDecimal assetId;

    public ContractAssetId() {
    }
    public BigDecimal getContractId() {        return contractId;    }    public void setContractId(BigDecimal contractId) {        this.contractId = contractId;    }    public BigDecimal getAssetId() {        return assetId;    }    public void setAssetId(BigDecimal assetId) {        this.assetId = assetId;    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ContractAssetId that)) {
            return false;
        }
        return Objects.equals(contractId, that.contractId) && Objects.equals(assetId, that.assetId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(contractId, assetId);
    }
}
