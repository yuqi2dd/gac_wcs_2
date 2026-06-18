package com.worldline.wcs.base.jpa.kcss;

import java.io.Serializable;
import java.util.Objects;

public class KcssProtocolId implements Serializable {

    private Long dlrId;
    private String protocolCode;

    public KcssProtocolId() {
    }
    public Long getDlrId() {        return dlrId;    }    public void setDlrId(Long dlrId) {        this.dlrId = dlrId;    }    public String getProtocolCode() {        return protocolCode;    }    public void setProtocolCode(String protocolCode) {        this.protocolCode = protocolCode;    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof KcssProtocolId that)) {
            return false;
        }
        return Objects.equals(dlrId, that.dlrId) && Objects.equals(protocolCode, that.protocolCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(dlrId, protocolCode);
    }
}
