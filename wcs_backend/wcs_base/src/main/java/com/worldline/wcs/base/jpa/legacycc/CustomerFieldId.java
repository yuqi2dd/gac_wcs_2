package com.worldline.wcs.base.jpa.legacycc;

import java.io.Serializable;
import java.util.Objects;

public class CustomerFieldId implements Serializable {

    private String custnbr;
    private String banknbr;

    public CustomerFieldId() {
    }
    public String getCustnbr() {        return custnbr;    }    public void setCustnbr(String custnbr) {        this.custnbr = custnbr;    }    public String getBanknbr() {        return banknbr;    }    public void setBanknbr(String banknbr) {        this.banknbr = banknbr;    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CustomerFieldId that)) {
            return false;
        }
        return Objects.equals(custnbr, that.custnbr) && Objects.equals(banknbr, that.banknbr);
    }

    @Override
    public int hashCode() {
        return Objects.hash(custnbr, banknbr);
    }
}
