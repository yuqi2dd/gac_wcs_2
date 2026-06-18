package com.worldline.wcs.base.jpa.legacycc;

import java.io.Serializable;
import java.util.Objects;

public class CreditInfoQueryRequestId implements Serializable {

    private String custId;
    private String custName;

    public CreditInfoQueryRequestId() {
    }
    public String getCustId() {        return custId;    }    public void setCustId(String custId) {        this.custId = custId;    }    public String getCustName() {        return custName;    }    public void setCustName(String custName) {        this.custName = custName;    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CreditInfoQueryRequestId that)) {
            return false;
        }
        return Objects.equals(custId, that.custId) && Objects.equals(custName, that.custName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(custId, custName);
    }
}
