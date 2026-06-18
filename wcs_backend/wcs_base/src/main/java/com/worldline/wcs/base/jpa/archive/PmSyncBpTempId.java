package com.worldline.wcs.base.jpa.archive;

import java.io.Serializable;
import java.util.Objects;

public class PmSyncBpTempId implements Serializable {

    private String businessPartnerId;

    public PmSyncBpTempId() {
    }
    public String getBusinessPartnerId() {        return businessPartnerId;    }    public void setBusinessPartnerId(String businessPartnerId) {        this.businessPartnerId = businessPartnerId;    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PmSyncBpTempId that)) {
            return false;
        }
        return Objects.equals(businessPartnerId, that.businessPartnerId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(businessPartnerId);
    }
}
