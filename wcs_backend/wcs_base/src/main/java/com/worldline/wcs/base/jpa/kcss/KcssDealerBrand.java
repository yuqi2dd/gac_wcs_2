package com.worldline.wcs.base.jpa.kcss;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@IdClass(KcssDealerBrandId.class)
@Table(name = "WCS_DEALER_BRAND_DIM")
public class KcssDealerBrand {

    @Id
    @Column(name = "DLR_ID")
    private Long dlrId;

    @Id
    @Column(name = "DLR_CODE", nullable = false, length = 200)
    private String dlrCode;

    @Column(name = "DLR_NAME", length = 200)
    private String dlrName;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "LATEST_ACTIVE_DATE")
    private Date latestActiveDate;

    public Long getDlrId() {
        return dlrId;
    }

    public void setDlrId(Long dlrId) {
        this.dlrId = dlrId;
    }

    public String getDlrCode() {
        return dlrCode;
    }

    public void setDlrCode(String dlrCode) {
        this.dlrCode = dlrCode;
    }

    public String getDlrName() {
        return dlrName;
    }

    public void setDlrName(String dlrName) {
        this.dlrName = dlrName;
    }

    public Date getLatestActiveDate() {
        return latestActiveDate;
    }

    public void setLatestActiveDate(Date latestActiveDate) {
        this.latestActiveDate = latestActiveDate;
    }
}
