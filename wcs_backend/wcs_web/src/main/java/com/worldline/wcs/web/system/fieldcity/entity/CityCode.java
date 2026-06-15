package com.worldline.wcs.web.system.fieldcity.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * 城市代码表。
 */
@Entity
@Table(name = "CITY_CODE")
public class CityCode {

    @Id
    @Column(name = "CITY_CDE")
    private String cityCde;

    @Column(name = "CITY_NME")
    private String cityNme;

    @Column(name = "STATE_CDE")
    private String stateCde;

    public String getCityCde() {
        return cityCde;
    }

    public void setCityCde(String cityCde) {
        this.cityCde = cityCde;
    }

    public String getCityNme() {
        return cityNme;
    }

    public void setCityNme(String cityNme) {
        this.cityNme = cityNme;
    }

    public String getStateCde() {
        return stateCde;
    }

    public void setStateCde(String stateCde) {
        this.stateCde = stateCde;
    }
}
