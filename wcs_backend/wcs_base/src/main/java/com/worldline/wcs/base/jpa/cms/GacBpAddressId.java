package com.worldline.wcs.base.jpa.cms;

import java.io.Serializable;
import java.util.Objects;

public class GacBpAddressId implements Serializable {

    private Integer addressSeq;
    private Long bpMain;

    public GacBpAddressId() {
    }
    public Integer getAddressSeq() {        return addressSeq;    }    public void setAddressSeq(Integer addressSeq) {        this.addressSeq = addressSeq;    }    public Long getBpMain() {        return bpMain;    }    public void setBpMain(Long bpMain) {        this.bpMain = bpMain;    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof GacBpAddressId that)) {
            return false;
        }
        return Objects.equals(addressSeq, that.addressSeq) && Objects.equals(bpMain, that.bpMain);
    }

    @Override
    public int hashCode() {
        return Objects.hash(addressSeq, bpMain);
    }
}
