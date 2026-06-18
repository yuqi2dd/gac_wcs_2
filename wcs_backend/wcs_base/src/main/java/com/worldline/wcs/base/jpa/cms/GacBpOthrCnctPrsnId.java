package com.worldline.wcs.base.jpa.cms;

import java.io.Serializable;
import java.util.Objects;

public class GacBpOthrCnctPrsnId implements Serializable {

    private Long businessPartnerId;
    private Long seqId;

    public GacBpOthrCnctPrsnId() {
    }
    public Long getBusinessPartnerId() {        return businessPartnerId;    }    public void setBusinessPartnerId(Long businessPartnerId) {        this.businessPartnerId = businessPartnerId;    }    public Long getSeqId() {        return seqId;    }    public void setSeqId(Long seqId) {        this.seqId = seqId;    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof GacBpOthrCnctPrsnId that)) {
            return false;
        }
        return Objects.equals(businessPartnerId, that.businessPartnerId) && Objects.equals(seqId, that.seqId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(businessPartnerId, seqId);
    }
}
