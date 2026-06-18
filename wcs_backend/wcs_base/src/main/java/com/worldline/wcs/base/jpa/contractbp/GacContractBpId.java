package com.worldline.wcs.base.jpa.contractbp;

import java.io.Serializable;
import java.util.Objects;

public class GacContractBpId implements Serializable {

    private String contractId;
    private Long businessPartnerId;
    private String roleCde;

    public GacContractBpId() {
    }
    public String getContractId() {        return contractId;    }    public void setContractId(String contractId) {        this.contractId = contractId;    }    public Long getBusinessPartnerId() {        return businessPartnerId;    }    public void setBusinessPartnerId(Long businessPartnerId) {        this.businessPartnerId = businessPartnerId;    }    public String getRoleCde() {        return roleCde;    }    public void setRoleCde(String roleCde) {        this.roleCde = roleCde;    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof GacContractBpId that)) {
            return false;
        }
        return Objects.equals(contractId, that.contractId) && Objects.equals(businessPartnerId, that.businessPartnerId) && Objects.equals(roleCde, that.roleCde);
    }

    @Override
    public int hashCode() {
        return Objects.hash(contractId, businessPartnerId, roleCde);
    }
}
