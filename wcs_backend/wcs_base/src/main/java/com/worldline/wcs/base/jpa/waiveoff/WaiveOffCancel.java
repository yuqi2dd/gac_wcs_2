package com.worldline.wcs.base.jpa.waiveoff;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "BD_WAIVEOFF_CANCEL")
public class WaiveOffCancel {

    @Id
    @Column(name = "ID", length = 32)
    private String id;

    @Column(name = "waiveoff_Id", length = 20)
    private String waiveoffId;

    @Column(name = "proc_Inst_Id", length = 32)
    private String procInstId;

    @Column(name = "CASE_ID", length = 20)
    private String caseId;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "cancel_time")
    private Date cancelTime;

    @Column(name = "cancel_User", length = 20)
    private String cancelUser;

    @Column(name = "cancel_Reason", length = 500)
    private String cancelReason;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getWaiveoffId() {
        return waiveoffId;
    }

    public void setWaiveoffId(String waiveoffId) {
        this.waiveoffId = waiveoffId;
    }

    public String getProcInstId() {
        return procInstId;
    }

    public void setProcInstId(String procInstId) {
        this.procInstId = procInstId;
    }

    public String getCaseId() {
        return caseId;
    }

    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }

    public Date getCancelTime() {
        return cancelTime;
    }

    public void setCancelTime(Date cancelTime) {
        this.cancelTime = cancelTime;
    }

    public String getCancelUser() {
        return cancelUser;
    }

    public void setCancelUser(String cancelUser) {
        this.cancelUser = cancelUser;
    }

    public String getCancelReason() {
        return cancelReason;
    }

    public void setCancelReason(String cancelReason) {
        this.cancelReason = cancelReason;
    }
}
