package com.worldline.wcs.base.jpa.legacyframe;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "CT_REPORT_CATEGORY")
public class ReportCategory {

    @Id
    @Column(name = "REPORT_CATEGORY_ID", length = 4)
    private String reportCategoryId;

    @Column(name = "REPORT_CATEGORY_NAME", length = 60)
    private String reportCategoryName;

    @Column(name = "REPORT_CATEGORY_NAME_EN", length = 60)
    private String reportCategoryNameEn;

    public String getReportCategoryId() {
        return reportCategoryId;
    }

    public void setReportCategoryId(String reportCategoryId) {
        this.reportCategoryId = reportCategoryId;
    }

    public String getReportCategoryName() {
        return reportCategoryName;
    }

    public void setReportCategoryName(String reportCategoryName) {
        this.reportCategoryName = reportCategoryName;
    }

    public String getReportCategoryNameEn() {
        return reportCategoryNameEn;
    }

    public void setReportCategoryNameEn(String reportCategoryNameEn) {
        this.reportCategoryNameEn = reportCategoryNameEn;
    }
}
