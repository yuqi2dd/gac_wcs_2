package com.worldline.wcs.base.jpa.legacycc;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "PM_WHITE_LIST_ASSIGN")
public class AgentWhiteListItem {

    @Id
    @Column(name = "WHITELIST_ID", length = 32)
    private String whiteListId;

    @Column(name = "CUSTIDNBR")
    private String custidnbr;

    @Column(name = "CRDNBR")
    private String crdnbr;

    @Column(name = "ACCTNBR")
    private String acctnbr;

    public String getWhiteListId() {
        return whiteListId;
    }

    public void setWhiteListId(String whiteListId) {
        this.whiteListId = whiteListId;
    }

    public String getCustidnbr() {
        return custidnbr;
    }

    public void setCustidnbr(String custidnbr) {
        this.custidnbr = custidnbr;
    }

    public String getCrdnbr() {
        return crdnbr;
    }

    public void setCrdnbr(String crdnbr) {
        this.crdnbr = crdnbr;
    }

    public String getAcctnbr() {
        return acctnbr;
    }

    public void setAcctnbr(String acctnbr) {
        this.acctnbr = acctnbr;
    }
}
