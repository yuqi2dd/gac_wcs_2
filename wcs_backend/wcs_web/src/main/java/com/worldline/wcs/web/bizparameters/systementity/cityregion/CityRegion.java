package com.worldline.wcs.web.bizparameters.systementity.cityregion;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "CT_REGION")
public class CityRegion {

    @Id
    @Column(name = "REGION_CODE", nullable = false, length = 4)
    private String regionCode;

    @Column(name = "REGION_NAME")
    private String regionName;

    @Column(name = "REGION_DESC")
    private String regionDesc;

    @Column(name = "REGION_NAME_EN")
    private String regionNameEn;

    @Column(name = "REGION_DESC_EN")
    private String regionDescEn;

    @Column(name = "IS_VALID")
    private String isvalid;

    public String getRegionCode() {
        return regionCode;
    }

    public void setRegionCode(String regionCode) {
        this.regionCode = regionCode;
    }

    public String getRegionName() {
        return regionName;
    }

    public void setRegionName(String regionName) {
        this.regionName = regionName;
    }

    public String getRegionDesc() {
        return regionDesc;
    }

    public void setRegionDesc(String regionDesc) {
        this.regionDesc = regionDesc;
    }

    public String getRegionNameEn() {
        return regionNameEn;
    }

    public void setRegionNameEn(String regionNameEn) {
        this.regionNameEn = regionNameEn;
    }

    public String getRegionDescEn() {
        return regionDescEn;
    }

    public void setRegionDescEn(String regionDescEn) {
        this.regionDescEn = regionDescEn;
    }

    public String getIsvalid() {
        return isvalid;
    }

    public void setIsvalid(String isvalid) {
        this.isvalid = isvalid;
    }
}
