package com.worldline.wcs.base.jpa.cms;

import java.io.Serializable;
import java.util.Objects;

public class GacBpPhoneId implements Serializable {

    private Integer phoneSeq;
    private Long bpMain;

    public GacBpPhoneId() {
    }
    public Integer getPhoneSeq() {        return phoneSeq;    }    public void setPhoneSeq(Integer phoneSeq) {        this.phoneSeq = phoneSeq;    }    public Long getBpMain() {        return bpMain;    }    public void setBpMain(Long bpMain) {        this.bpMain = bpMain;    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof GacBpPhoneId that)) {
            return false;
        }
        return Objects.equals(phoneSeq, that.phoneSeq) && Objects.equals(bpMain, that.bpMain);
    }

    @Override
    public int hashCode() {
        return Objects.hash(phoneSeq, bpMain);
    }
}
