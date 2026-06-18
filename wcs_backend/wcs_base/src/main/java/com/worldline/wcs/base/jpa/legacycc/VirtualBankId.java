package com.worldline.wcs.base.jpa.legacycc;

import java.io.Serializable;
import java.util.Objects;

public class VirtualBankId implements Serializable {

    private String bankNbr;
    private String branchNbr;

    public VirtualBankId() {
    }
    public String getBankNbr() {        return bankNbr;    }    public void setBankNbr(String bankNbr) {        this.bankNbr = bankNbr;    }    public String getBranchNbr() {        return branchNbr;    }    public void setBranchNbr(String branchNbr) {        this.branchNbr = branchNbr;    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof VirtualBankId that)) {
            return false;
        }
        return Objects.equals(bankNbr, that.bankNbr) && Objects.equals(branchNbr, that.branchNbr);
    }

    @Override
    public int hashCode() {
        return Objects.hash(bankNbr, branchNbr);
    }
}
