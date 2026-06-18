package com.worldline.wcs.base.jpa.outsource;

import java.io.Serializable;
import java.util.Objects;

public class OutsourceCityId implements Serializable {

    private String cityCde;
    private String positionId;

    public OutsourceCityId() {
    }
    public String getCityCde() {        return cityCde;    }    public void setCityCde(String cityCde) {        this.cityCde = cityCde;    }    public String getPositionId() {        return positionId;    }    public void setPositionId(String positionId) {        this.positionId = positionId;    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof OutsourceCityId that)) {
            return false;
        }
        return Objects.equals(cityCde, that.cityCde) && Objects.equals(positionId, that.positionId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(cityCde, positionId);
    }
}
