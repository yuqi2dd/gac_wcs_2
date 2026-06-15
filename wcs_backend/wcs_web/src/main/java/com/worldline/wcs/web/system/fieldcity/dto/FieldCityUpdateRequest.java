package com.worldline.wcs.web.system.fieldcity.dto;

public class FieldCityUpdateRequest {

    private String mappingType;
    private Integer power;

    public String getMappingType() {
        return mappingType;
    }

    public void setMappingType(String mappingType) {
        this.mappingType = mappingType;
    }

    public Integer getPower() {
        return power;
    }

    public void setPower(Integer power) {
        this.power = power;
    }
}
