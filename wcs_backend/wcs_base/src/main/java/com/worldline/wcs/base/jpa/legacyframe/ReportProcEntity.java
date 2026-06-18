package com.worldline.wcs.base.jpa.legacyframe;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "RP_REPORT_PROC_EITY")
public class ReportProcEntity {

    @Id
    @Column(name = "id")
    private String id;

    @Column(name = "reportProcName")
    private String reportProcName;

    @Temporal(TemporalType.DATE)
    @Column(name = "bizDate")
    private Date bizDate;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "executeTime")
    private Date executeTime;

    @Column(name = "Result")
    private String result;

    public String getReportProcName() {
        return reportProcName;
    }

    public void setReportProcName(String reportProcName) {
        this.reportProcName = reportProcName;
    }

    public Date getBizDate() {
        return bizDate;
    }

    public void setBizDate(Date bizDate) {
        this.bizDate = bizDate;
    }

    public Date getExecuteTime() {
        return executeTime;
    }

    public void setExecuteTime(Date executeTime) {
        this.executeTime = executeTime;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

}
