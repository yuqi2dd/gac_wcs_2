package com.worldline.wcs.base.jpa.kcss;

import java.io.Serializable;
import java.util.Objects;

public class KcssDealerBrandId implements Serializable {

    private Long dlrId;
    private String dlrCode;

    public KcssDealerBrandId() {
    }
    public Long getDlrId() {        return dlrId;    }    public void setDlrId(Long dlrId) {        this.dlrId = dlrId;    }    public String getDlrCode() {        return dlrCode;    }    public void setDlrCode(String dlrCode) {        this.dlrCode = dlrCode;    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof KcssDealerBrandId that)) {
            return false;
        }
        return Objects.equals(dlrId, that.dlrId) && Objects.equals(dlrCode, that.dlrCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(dlrId, dlrCode);
    }
}
