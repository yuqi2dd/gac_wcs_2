package com.worldline.wcs.base.jpa.outsource;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@IdClass(OutsourceCityId.class)
@Table(name = "CT_OUTSOURCE_CITY")
public class OutsourceCity {

    @Id
    @Column(name = "CITY_CDE", length = 5)
    private String cityCde;

    @Id
    @Column(name = "POSITION_ID", length = 10)
    private String positionId;

    @Column(name = "CITY_NAME", nullable = false, length = 30)
    private String cityName;

    @Column(name = "UPDATE_BY", nullable = false)
    private String updateBy;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "UPDATE_TIME", nullable = false)
    private Date updateTime;

    @Column(name = "POWER_ONE", nullable = false)
    private Integer powerOne;

    @Column(name = "POWER_TWO", nullable = false)
    private Integer powerTwo;

    @Column(name = "POWER_THR", nullable = false)
    private Integer powerThr;

    @Column(name = "POWER_FOUR", nullable = false)
    private Integer powerFour;

    @Column(name = "POWER_FIVE", nullable = false)
    private Integer powerFive;

    @Column(name = "POWER_SIX", nullable = false)
    private Integer powerSix;

    @Column(name = "POWER_SEVEN", nullable = false)
    private Integer powerSeven;

    @Column(name = "POWER_EIGHT", nullable = false)
    private Integer powerEight;

    public String getCityCde() {
        return cityCde;
    }

    public void setCityCde(String cityCde) {
        this.cityCde = cityCde;
    }

    public String getPositionId() {
        return positionId;
    }

    public void setPositionId(String positionId) {
        this.positionId = positionId;
    }

    public String getCityName() {
        return cityName;
    }

    public void setCityName(String cityName) {
        this.cityName = cityName;
    }

    public String getUpdateBy() {
        return updateBy;
    }

    public void setUpdateBy(String updateBy) {
        this.updateBy = updateBy;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    public Integer getPowerOne() {
        return powerOne;
    }

    public void setPowerOne(Integer powerOne) {
        this.powerOne = powerOne;
    }

    public Integer getPowerTwo() {
        return powerTwo;
    }

    public void setPowerTwo(Integer powerTwo) {
        this.powerTwo = powerTwo;
    }

    public Integer getPowerThr() {
        return powerThr;
    }

    public void setPowerThr(Integer powerThr) {
        this.powerThr = powerThr;
    }

    public Integer getPowerFour() {
        return powerFour;
    }

    public void setPowerFour(Integer powerFour) {
        this.powerFour = powerFour;
    }

    public Integer getPowerFive() {
        return powerFive;
    }

    public void setPowerFive(Integer powerFive) {
        this.powerFive = powerFive;
    }

    public Integer getPowerSix() {
        return powerSix;
    }

    public void setPowerSix(Integer powerSix) {
        this.powerSix = powerSix;
    }

    public Integer getPowerSeven() {
        return powerSeven;
    }

    public void setPowerSeven(Integer powerSeven) {
        this.powerSeven = powerSeven;
    }

    public Integer getPowerEight() {
        return powerEight;
    }

    public void setPowerEight(Integer powerEight) {
        this.powerEight = powerEight;
    }
}
