package com.worldline.wcs.base.jpa.legacyframe;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "RP_REPORT")
public class Report {

    @Id
    @Column(name = "REPORT_NUMBER", length = 8)
    private String reportNumber;

    @Column(name = "REPORT_NAME", length = 60)
    private String reportName;

    @Column(name = "REPORT_NAME_EN", length = 60)
    private String reportNameEn;

    @Column(name = "REPORT_PERIOD", length = 1)
    private String reportPeriod;

    @Column(name = "RP_TEMPLATE_NAME", length = 30)
    private String rpTemplateName;

    @Column(name = "RP_TEMPLATE_NAME_EN", length = 30)
    private String rpTemplateNameEn;

    @Column(name = "SQL_KEY", length = 30)
    private String sqlKey;

    @Column(name = "ISSUCCESS")
    private Integer isSuccess;

    @Column(name = "REPORT_TYPE_ID", nullable = false, length = 4)
    private String reportType;

    public String getReportNumber() {
        return reportNumber;
    }

    public void setReportNumber(String reportNumber) {
        this.reportNumber = reportNumber;
    }

    public String getReportName() {
        return reportName;
    }

    public void setReportName(String reportName) {
        this.reportName = reportName;
    }

    public String getReportNameEn() {
        return reportNameEn;
    }

    public void setReportNameEn(String reportNameEn) {
        this.reportNameEn = reportNameEn;
    }

    public String getReportPeriod() {
        return reportPeriod;
    }

    public void setReportPeriod(String reportPeriod) {
        this.reportPeriod = reportPeriod;
    }

    public String getRpTemplateName() {
        return rpTemplateName;
    }

    public void setRpTemplateName(String rpTemplateName) {
        this.rpTemplateName = rpTemplateName;
    }

    public String getRpTemplateNameEn() {
        return rpTemplateNameEn;
    }

    public void setRpTemplateNameEn(String rpTemplateNameEn) {
        this.rpTemplateNameEn = rpTemplateNameEn;
    }

    public String getSqlKey() {
        return sqlKey;
    }

    public void setSqlKey(String sqlKey) {
        this.sqlKey = sqlKey;
    }

    public Integer getIsSuccess() {
        return isSuccess;
    }

    public void setIsSuccess(Integer isSuccess) {
        this.isSuccess = isSuccess;
    }

    public String getReportType() {
        return reportType;
    }

    public void setReportType(String reportType) {
        this.reportType = reportType;
    }
}
