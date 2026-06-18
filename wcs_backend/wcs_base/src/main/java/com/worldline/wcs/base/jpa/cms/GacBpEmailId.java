package com.worldline.wcs.base.jpa.cms;

import java.io.Serializable;
import java.util.Objects;

public class GacBpEmailId implements Serializable {

    private Long businessPartnerId;
    private Long emailSeq;

    public GacBpEmailId() {
    }
    public Long getBusinessPartnerId() {        return businessPartnerId;    }    public void setBusinessPartnerId(Long businessPartnerId) {        this.businessPartnerId = businessPartnerId;    }    public Long getEmailSeq() {        return emailSeq;    }    public void setEmailSeq(Long emailSeq) {        this.emailSeq = emailSeq;    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof GacBpEmailId that)) {
            return false;
        }
        return Objects.equals(businessPartnerId, that.businessPartnerId) && Objects.equals(emailSeq, that.emailSeq);
    }

    @Override
    public int hashCode() {
        return Objects.hash(businessPartnerId, emailSeq);
    }
}
