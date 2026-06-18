package com.worldline.wcs.base.jpa.legacyframe;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "RP_ROLE_REPORT")
public class RoleReport {

    @Id
    @Column(name = "ID")
    private Integer id;

    @Column(name = "ROLE_ID", nullable = false, length = 10)
    private String roleId;

    @Column(name = "REPORT_NUMBER", length = 8)
    private String reportNumber;

    @Column(name = "REPORT_TYPE_ID", length = 4)
    private String reportTypeId;

    @Column(name = "REPORT_CATEGORY_ID", length = 4)
    private String reportCategoryId;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getRoleId() {
        return roleId;
    }

    public void setRoleId(String roleId) {
        this.roleId = roleId;
    }

    public String getReportNumber() {
        return reportNumber;
    }

    public void setReportNumber(String reportNumber) {
        this.reportNumber = reportNumber;
    }

    public String getReportTypeId() {
        return reportTypeId;
    }

    public void setReportTypeId(String reportTypeId) {
        this.reportTypeId = reportTypeId;
    }

    public String getReportCategoryId() {
        return reportCategoryId;
    }

    public void setReportCategoryId(String reportCategoryId) {
        this.reportCategoryId = reportCategoryId;
    }
}
