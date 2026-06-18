package com.worldline.wcs.base.jpa.legacycc;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "REGION_INFO")
public class RegionInfo {

    @Id
    @Column(name = "CODE", nullable = false, length = 6)
    private String code;

    @Column(name = "DORM", nullable = false, length = 6)
    private String dorm;

    @Column(name = "PROVINCE", nullable = false, length = 50)
    private String province;

    @Column(name = "CITY", nullable = false, length = 50)
    private String city;

    @Column(name = "CITY_AGENT", nullable = false, length = 50)
    private String cityAgent;

    @Column(name = "CITY_BRCH", nullable = false, length = 50)
    private String cityBranch;

    @Column(name = "CITY_BRCH_CODE", nullable = false, length = 5)
    private String cityBranchCode;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getDorm() {
        return dorm;
    }

    public void setDorm(String dorm) {
        this.dorm = dorm;
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getCityAgent() {
        return cityAgent;
    }

    public void setCityAgent(String cityAgent) {
        this.cityAgent = cityAgent;
    }

    public String getCityBranch() {
        return cityBranch;
    }

    public void setCityBranch(String cityBranch) {
        this.cityBranch = cityBranch;
    }

    public String getCityBranchCode() {
        return cityBranchCode;
    }

    public void setCityBranchCode(String cityBranchCode) {
        this.cityBranchCode = cityBranchCode;
    }
}
