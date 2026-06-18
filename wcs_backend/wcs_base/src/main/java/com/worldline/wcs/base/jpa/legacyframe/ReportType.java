package com.worldline.wcs.base.jpa.legacyframe;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "RP_REPORT_TYPE")
public class ReportType {

    @Id
    @Column(name = "REPORT_TYPE_ID", length = 4)
    private String reportTypeId;

    @Column(name = "REPORT_TYPE_NAME", nullable = false, length = 60)
    private String reportTypeName;

    @Column(name = "REPORT_TYPE_NAME_EN", length = 60)
    private String reportTypeNameEn;

    @Column(name = "REPORT_CATEGORY_ID", length = 4)
    private String reportCategoryId;

    @Column(name = "RP_HTMLPX_PATH", length = 50)
    private String rpHtmlpxPath;

    @Column(name = "RP_TEMPLATE_PATH", length = 50)
    private String rpTemplatePath;

    @Column(name = "REPORT_TYPE_DESC", length = 40)
    private String reportTypeDesc;

    @Column(name = "REPORT_TYPE_DESC_EN", length = 40)
    private String reportTypeDescEn;

    @Column(name = "FILTER_FIELD", length = 20)
    private String filterField;

    @Column(name = "ISEXPORT")
    private Integer isExport;

    public String getReportTypeId() {
        return reportTypeId;
    }

    public void setReportTypeId(String reportTypeId) {
        this.reportTypeId = reportTypeId;
    }

    public String getReportTypeName() {
        return reportTypeName;
    }

    public void setReportTypeName(String reportTypeName) {
        this.reportTypeName = reportTypeName;
    }

    public String getReportTypeNameEn() {
        return reportTypeNameEn;
    }

    public void setReportTypeNameEn(String reportTypeNameEn) {
        this.reportTypeNameEn = reportTypeNameEn;
    }

    public String getReportCategoryId() {
        return reportCategoryId;
    }

    public void setReportCategoryId(String reportCategoryId) {
        this.reportCategoryId = reportCategoryId;
    }

    public String getRpHtmlpxPath() {
        return rpHtmlpxPath;
    }

    public void setRpHtmlpxPath(String rpHtmlpxPath) {
        this.rpHtmlpxPath = rpHtmlpxPath;
    }

    public String getRpTemplatePath() {
        return rpTemplatePath;
    }

    public void setRpTemplatePath(String rpTemplatePath) {
        this.rpTemplatePath = rpTemplatePath;
    }

    public String getReportTypeDesc() {
        return reportTypeDesc;
    }

    public void setReportTypeDesc(String reportTypeDesc) {
        this.reportTypeDesc = reportTypeDesc;
    }

    public String getReportTypeDescEn() {
        return reportTypeDescEn;
    }

    public void setReportTypeDescEn(String reportTypeDescEn) {
        this.reportTypeDescEn = reportTypeDescEn;
    }

    public String getFilterField() {
        return filterField;
    }

    public void setFilterField(String filterField) {
        this.filterField = filterField;
    }

    public Integer getIsExport() {
        return isExport;
    }

    public void setIsExport(Integer isExport) {
        this.isExport = isExport;
    }
}
