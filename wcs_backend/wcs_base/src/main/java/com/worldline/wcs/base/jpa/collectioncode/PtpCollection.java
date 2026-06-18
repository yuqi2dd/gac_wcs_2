package com.worldline.wcs.base.jpa.collectioncode;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.math.BigDecimal;
import java.util.Date;

@Entity
@Table(name = "BD_PTP_COLLECTION")
public class PtpCollection {

    @Id
    @Column(name = "COLLECTION_ID", length = 20)
    private String collectionId;

    @Column(name = "COLLECTION_CODE_NAME", nullable = false, length = 30)
    private String collectionCodeName;

    @Column(name = "COLLECTION_RESULT", length = 20)
    private String collectionResult;

    @Temporal(TemporalType.DATE)
    @Column(name = "COMMIT_DATE")
    private Date commitDate;

    @Column(name = "COMMIT_AMOUNT", precision = 18, scale = 5)
    private BigDecimal commitAmount;

    @Column(name = "PAYMENT_AMOUNT", precision = 18, scale = 5)
    private BigDecimal paymentAmount;

    public String getCollectionId() {
        return collectionId;
    }

    public void setCollectionId(String collectionId) {
        this.collectionId = collectionId;
    }

    public String getCollectionCodeName() {
        return collectionCodeName;
    }

    public void setCollectionCodeName(String collectionCodeName) {
        this.collectionCodeName = collectionCodeName;
    }

    public String getCollectionResult() {
        return collectionResult;
    }

    public void setCollectionResult(String collectionResult) {
        this.collectionResult = collectionResult;
    }

    public Date getCommitDate() {
        return commitDate;
    }

    public void setCommitDate(Date commitDate) {
        this.commitDate = commitDate;
    }

    public BigDecimal getCommitAmount() {
        return commitAmount;
    }

    public void setCommitAmount(BigDecimal commitAmount) {
        this.commitAmount = commitAmount;
    }

    public BigDecimal getPaymentAmount() {
        return paymentAmount;
    }

    public void setPaymentAmount(BigDecimal paymentAmount) {
        this.paymentAmount = paymentAmount;
    }
}
