package com.worldline.wcs.base.jpa.litbackinfo;

import java.io.Serializable;
import java.util.Objects;

public class MiddlelitegationId implements Serializable {

    private Long seqno;
    private String contractno;

    public MiddlelitegationId() {
    }
    public Long getSeqno() {        return seqno;    }    public void setSeqno(Long seqno) {        this.seqno = seqno;    }    public String getContractno() {        return contractno;    }    public void setContractno(String contractno) {        this.contractno = contractno;    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof MiddlelitegationId that)) {
            return false;
        }
        return Objects.equals(seqno, that.seqno) && Objects.equals(contractno, that.contractno);
    }

    @Override
    public int hashCode() {
        return Objects.hash(seqno, contractno);
    }
}
