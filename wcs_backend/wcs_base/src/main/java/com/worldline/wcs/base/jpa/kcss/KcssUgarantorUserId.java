package com.worldline.wcs.base.jpa.kcss;

import java.io.Serializable;
import java.util.Objects;

public class KcssUgarantorUserId implements Serializable {

    private Long dlrId;
    private String idNo;

    public KcssUgarantorUserId() {
    }
    public Long getDlrId() {        return dlrId;    }    public void setDlrId(Long dlrId) {        this.dlrId = dlrId;    }    public String getIdNo() {        return idNo;    }    public void setIdNo(String idNo) {        this.idNo = idNo;    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof KcssUgarantorUserId that)) {
            return false;
        }
        return Objects.equals(dlrId, that.dlrId) && Objects.equals(idNo, that.idNo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(dlrId, idNo);
    }
}
