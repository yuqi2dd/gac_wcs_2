package com.worldline.wcs.web.system.fieldcity.entity;

import java.io.Serializable;
import java.util.Objects;

/**
 * 城市岗位权重映射复合主键。
 */
public class FieldCityId implements Serializable {

    private String cityCde;
    private String positionId;

    public FieldCityId() {
    }

    public FieldCityId(String cityCde, String positionId) {
        this.cityCde = cityCde;
        this.positionId = positionId;
    }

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

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof FieldCityId that)) {
            return false;
        }
        return Objects.equals(cityCde, that.cityCde) && Objects.equals(positionId, that.positionId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(cityCde, positionId);
    }
}
