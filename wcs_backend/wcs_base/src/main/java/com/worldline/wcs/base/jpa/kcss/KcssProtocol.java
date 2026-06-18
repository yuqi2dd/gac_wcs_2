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
@IdClass(KcssProtocolId.class)
@Table(name = "WCS_PROTOCOL_DIM")
public class KcssProtocol {

    @Id
    @Column(name = "DLR_ID")
    private Long dlrId;

    @Id
    @Column(name = "PROTOCOL_CODE", length = 200)
    private String protocolCode;

    @Column(name = "DLR_NAME", length = 2000)
    private String dlrName;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "SIGN_COMPLETE_DATE")
    private Date signCompleteDate;

    public Long getDlrId() {
        return dlrId;
    }

    public void setDlrId(Long dlrId) {
        this.dlrId = dlrId;
    }

    public String getProtocolCode() {
        return protocolCode;
    }

    public void setProtocolCode(String protocolCode) {
        this.protocolCode = protocolCode;
    }

    public String getDlrName() {
        return dlrName;
    }

    public void setDlrName(String dlrName) {
        this.dlrName = dlrName;
    }

    public Date getSignCompleteDate() {
        return signCompleteDate;
    }

    public void setSignCompleteDate(Date signCompleteDate) {
        this.signCompleteDate = signCompleteDate;
    }
}
