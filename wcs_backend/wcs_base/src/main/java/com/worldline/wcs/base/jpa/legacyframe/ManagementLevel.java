package com.worldline.wcs.base.jpa.legacyframe;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "CT_MANAGEMENT_LEVEL")
public class ManagementLevel {

    @Id
    @Column(name = "ML_ID", length = 3)
    private String mlId;

    @Column(name = "ML_NAME", nullable = false, length = 60)
    private String mlName;

    @Column(name = "ML_NAME_EN", length = 60)
    private String mlNameEn;

    @Column(name = "ISVALID", nullable = false, length = 1)
    private String isvalid;

    public String getMlId() {
        return mlId;
    }

    public void setMlId(String mlId) {
        this.mlId = mlId;
    }

    public String getMlName() {
        return mlName;
    }

    public void setMlName(String mlName) {
        this.mlName = mlName;
    }

    public String getMlNameEn() {
        return mlNameEn;
    }

    public void setMlNameEn(String mlNameEn) {
        this.mlNameEn = mlNameEn;
    }

    public String getIsvalid() {
        return isvalid;
    }

    public void setIsvalid(String isvalid) {
        this.isvalid = isvalid;
    }
}
