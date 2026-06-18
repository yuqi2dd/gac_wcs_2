package com.worldline.wcs.base.jpa.fieldcity.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/**
 * 鍩庡競涓庡矖浣嶆潈閲嶆槧灏勩€? */
@Entity
@IdClass(FieldCityId.class)
@Table(name = "CT_FIELD_CITY")
public class FieldCity {

    @Id
    @Column(name = "CITY_CDE")
    private String cityCde;

    @Id
    @Column(name = "POSITION_ID")
    private String positionId;

    @Column(name = "CITY_NAME")
    private String cityName;

    @Column(name = "POWER")
    private Integer power;

    @Column(name = "UPDATE_BY")
    private String updateBy;

    @Column(name = "UPDATE_TIME")
    private LocalDateTime updateTime;

    @Column(name = "IS_CONTROLLER")
    private String isController;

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

    public Integer getPower() {
        return power;
    }

    public void setPower(Integer power) {
        this.power = power;
    }

    public String getUpdateBy() {
        return updateBy;
    }

    public void setUpdateBy(String updateBy) {
        this.updateBy = updateBy;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }

    public String getIsController() {
        return isController;
    }

    public void setIsController(String isController) {
        this.isController = isController;
    }
}
