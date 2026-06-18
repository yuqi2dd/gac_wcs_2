package com.worldline.wcs.base.jpa.legacyframe;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "RP_REPORT_PROC_DEF")
public class ReportProcDef {

    @Id
    @Column(name = "ReportProcName", length = 40)
    private String reportProcName;

    @Column(name = "errorHandleType", length = 1)
    private String errorHandleType;

    @Column(name = "desc_")
    private String desc;

    @Column(name = "isvalid", length = 1)
    private String isvalid;

    public String getReportProcName() {
        return reportProcName;
    }

    public void setReportProcName(String reportProcName) {
        this.reportProcName = reportProcName;
    }

    public String getErrorHandleType() {
        return errorHandleType;
    }

    public void setErrorHandleType(String errorHandleType) {
        this.errorHandleType = errorHandleType;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public String getIsvalid() {
        return isvalid;
    }

    public void setIsvalid(String isvalid) {
        this.isvalid = isvalid;
    }
}
