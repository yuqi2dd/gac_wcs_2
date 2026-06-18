package com.worldline.wcs.base.jpa.legacycss;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;

import java.util.Date;

@Entity
@Table(name = "CT_CITY_INFO")
public class CityInfo {

    @Id
    @Column(name = "CITY_CODE", length = 5)
    private String cityCode;

    @Column(name = "CITY_NAME", nullable = false, length = 50)
    private String cityName;

    @Column(name = "REGION_CODE", nullable = false, length = 4)
    private String regionCode;

    @Column(name = "UPDATE_USER_ID", nullable = false, length = 255)
    private String modifyUser;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "UPDATE_DT", nullable = false)
    private Date modifyDatetime;

    public String getCityCode() {
        return cityCode;
    }

    public void setCityCode(String cityCode) {
        this.cityCode = cityCode;
    }

    public String getCityName() {
        return cityName;
    }

    public void setCityName(String cityName) {
        this.cityName = cityName;
    }

    public String getRegionCode() {
        return regionCode;
    }

    public void setRegionCode(String regionCode) {
        this.regionCode = regionCode;
    }

    public String getModifyUser() {
        return modifyUser;
    }

    public void setModifyUser(String modifyUser) {
        this.modifyUser = modifyUser;
    }

    public Date getModifyDatetime() {
        return modifyDatetime;
    }

    public void setModifyDatetime(Date modifyDatetime) {
        this.modifyDatetime = modifyDatetime;
    }

}
