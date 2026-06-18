package com.worldline.wcs.base.jpa.kcss;

import java.io.Serializable;
import java.util.Objects;

public class KcssUgarantorOrgId implements Serializable {

    private Long dlrId;
    private String unifiedSocialCreditCode;

    public KcssUgarantorOrgId() {
    }
    public Long getDlrId() {        return dlrId;    }    public void setDlrId(Long dlrId) {        this.dlrId = dlrId;    }    public String getUnifiedSocialCreditCode() {        return unifiedSocialCreditCode;    }    public void setUnifiedSocialCreditCode(String unifiedSocialCreditCode) {        this.unifiedSocialCreditCode = unifiedSocialCreditCode;    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof KcssUgarantorOrgId that)) {
            return false;
        }
        return Objects.equals(dlrId, that.dlrId) && Objects.equals(unifiedSocialCreditCode, that.unifiedSocialCreditCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(dlrId, unifiedSocialCreditCode);
    }
}
