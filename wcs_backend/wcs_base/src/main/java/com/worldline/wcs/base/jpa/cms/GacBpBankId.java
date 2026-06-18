package com.worldline.wcs.base.jpa.cms;

import java.io.Serializable;
import java.util.Objects;

public class GacBpBankId implements Serializable {

    private Long businessPartnerId;
    private Long accountSeq;

    public GacBpBankId() {
    }
    public Long getBusinessPartnerId() {        return businessPartnerId;    }    public void setBusinessPartnerId(Long businessPartnerId) {        this.businessPartnerId = businessPartnerId;    }    public Long getAccountSeq() {        return accountSeq;    }    public void setAccountSeq(Long accountSeq) {        this.accountSeq = accountSeq;    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof GacBpBankId that)) {
            return false;
        }
        return Objects.equals(businessPartnerId, that.businessPartnerId) && Objects.equals(accountSeq, that.accountSeq);
    }

    @Override
    public int hashCode() {
        return Objects.hash(businessPartnerId, accountSeq);
    }
}
