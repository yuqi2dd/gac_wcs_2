package com.worldline.wcs.base.jpa.telnbrmemo;

import java.io.Serializable;
import java.util.Objects;

public class TelnbrMemoId implements Serializable {

    private Long contractId;
    private String telNbr;

    public TelnbrMemoId() {
    }
    public Long getContractId() {        return contractId;    }    public void setContractId(Long contractId) {        this.contractId = contractId;    }    public String getTelNbr() {        return telNbr;    }    public void setTelNbr(String telNbr) {        this.telNbr = telNbr;    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TelnbrMemoId that)) {
            return false;
        }
        return Objects.equals(contractId, that.contractId) && Objects.equals(telNbr, that.telNbr);
    }

    @Override
    public int hashCode() {
        return Objects.hash(contractId, telNbr);
    }
}
