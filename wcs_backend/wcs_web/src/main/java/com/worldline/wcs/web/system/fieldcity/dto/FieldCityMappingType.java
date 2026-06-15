package com.worldline.wcs.web.system.fieldcity.dto;

import com.worldline.wcs.base.model.WcsException;

/**
 * 工作区域映射类型。
 */
public enum FieldCityMappingType {
    FIELD("N"),
    CONTROLLER("Y");

    private final String isControllerFlag;

    FieldCityMappingType(String isControllerFlag) {
        this.isControllerFlag = isControllerFlag;
    }

    public String getIsControllerFlag() {
        return isControllerFlag;
    }

    public static FieldCityMappingType from(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new WcsException("FIELD_CITY_INVALID_TYPE", "映射类型不能为空");
        }
        try {
            return FieldCityMappingType.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new WcsException("FIELD_CITY_INVALID_TYPE", "不支持的映射类型: " + value);
        }
    }
}
