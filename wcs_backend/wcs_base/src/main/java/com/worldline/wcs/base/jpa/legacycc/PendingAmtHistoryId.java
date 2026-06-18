package com.worldline.wcs.base.jpa.legacycc;

import java.io.Serializable;
import java.util.Date;
import java.util.Objects;

public class PendingAmtHistoryId implements Serializable {

    private String acctEntityId;
    private Date recordDate;

    public PendingAmtHistoryId() {
    }
    public String getAcctEntityId() {        return acctEntityId;    }    public void setAcctEntityId(String acctEntityId) {        this.acctEntityId = acctEntityId;    }    public Date getRecordDate() {        return recordDate;    }    public void setRecordDate(Date recordDate) {        this.recordDate = recordDate;    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PendingAmtHistoryId that)) {
            return false;
        }
        return Objects.equals(acctEntityId, that.acctEntityId) && Objects.equals(recordDate, that.recordDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(acctEntityId, recordDate);
    }
}
