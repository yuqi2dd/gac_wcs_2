package com.worldline.wcs.base.jpa.legacyframe;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "CT_PERFORMANCE")
public class Performance {

    @Id
    @Column(name = "PERFORMANCE_ID", length = 8)
    private String performanceId;

    @Column(name = "PERFORMANCE_NAME", length = 60)
    private String performanceName;

    @Column(name = "PERFORMANCE_NAME_EN", length = 60)
    private String performanceNameEn;

    @Column(name = "PERFORMANCE_DESCRIPTION", length = 90)
    private String performanceDescription;

    @Column(name = "PERFORMANCE_DESCRIPTION_EN", length = 90)
    private String performanceDescriptionEn;

    @Column(name = "ISVALID", nullable = false, length = 1)
    private String isvalid;

    public String getPerformanceId() {
        return performanceId;
    }

    public void setPerformanceId(String performanceId) {
        this.performanceId = performanceId;
    }

    public String getPerformanceName() {
        return performanceName;
    }

    public void setPerformanceName(String performanceName) {
        this.performanceName = performanceName;
    }

    public String getPerformanceNameEn() {
        return performanceNameEn;
    }

    public void setPerformanceNameEn(String performanceNameEn) {
        this.performanceNameEn = performanceNameEn;
    }

    public String getPerformanceDescription() {
        return performanceDescription;
    }

    public void setPerformanceDescription(String performanceDescription) {
        this.performanceDescription = performanceDescription;
    }

    public String getPerformanceDescriptionEn() {
        return performanceDescriptionEn;
    }

    public void setPerformanceDescriptionEn(String performanceDescriptionEn) {
        this.performanceDescriptionEn = performanceDescriptionEn;
    }

    public String getIsvalid() {
        return isvalid;
    }

    public void setIsvalid(String isvalid) {
        this.isvalid = isvalid;
    }
}
