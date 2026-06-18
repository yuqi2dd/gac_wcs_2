package com.worldline.wcs.base.jpa.legacycc;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@IdClass(CreditInfoQueryRequestId.class)
@Table(name = "CREDIT_INFO_REQUEST_REC")
public class CreditInfoQueryRequest {

    @Id
    @Column(name = "ID", nullable = false)
    private String custId;

    @Id
    @Column(name = "NAME", nullable = false)
    private String custName;

    @Column(name = "ID_TYPE", length = 8)
    private String idType;

    @Column(name = "REASON", length = 8)
    private String reason;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "REQUEST_TIME")
    private Date requestTime;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "RESPONSE_TIME")
    private Date responseTime;

    @Column(name = "REQUEST_FLAG")
    private Integer requestFlag;

    @Column(name = "GROUP", length = 30)
    private String group;

    @Column(name = "USER_ID")
    private String userId;

    public String getCustId() {
        return custId;
    }

    public void setCustId(String custId) {
        this.custId = custId;
    }

    public String getCustName() {
        return custName;
    }

    public void setCustName(String custName) {
        this.custName = custName;
    }

    public String getIdType() {
        return idType;
    }

    public void setIdType(String idType) {
        this.idType = idType;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Date getRequestTime() {
        return requestTime;
    }

    public void setRequestTime(Date requestTime) {
        this.requestTime = requestTime;
    }

    public Date getResponseTime() {
        return responseTime;
    }

    public void setResponseTime(Date responseTime) {
        this.responseTime = responseTime;
    }

    public Integer getRequestFlag() {
        return requestFlag;
    }

    public void setRequestFlag(Integer requestFlag) {
        this.requestFlag = requestFlag;
    }

    public String getGroup() {
        return group;
    }

    public void setGroup(String group) {
        this.group = group;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }
}
