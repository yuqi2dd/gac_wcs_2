package com.worldline.wcs.base.jpa.legacycc;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

@Entity
@IdClass(VirtualBankId.class)
@Table(name = "CT_VIRTUAL_BANK")
public class VirtualBank {

    @Id
    @Column(name = "BANK_NBR")
    private String bankNbr;

    @Id
    @Column(name = "BRANCH_NBR")
    private String branchNbr;

    @Column(name = "VIRTUAL_BANK_NBR", nullable = false)
    private String virtualBankNbr;

    public String getBankNbr() {
        return bankNbr;
    }

    public void setBankNbr(String bankNbr) {
        this.bankNbr = bankNbr;
    }

    public String getBranchNbr() {
        return branchNbr;
    }

    public void setBranchNbr(String branchNbr) {
        this.branchNbr = branchNbr;
    }

    public String getVirtualBankNbr() {
        return virtualBankNbr;
    }

    public void setVirtualBankNbr(String virtualBankNbr) {
        this.virtualBankNbr = virtualBankNbr;
    }
}
