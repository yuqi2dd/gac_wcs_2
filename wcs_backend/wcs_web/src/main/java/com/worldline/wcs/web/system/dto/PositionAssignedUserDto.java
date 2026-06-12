package com.worldline.wcs.web.system.dto;

public record PositionAssignedUserDto(
        String userId,
        String employeeNum,
        String userNameCn,
        String userNameEn,
        String phoneNum,
        Integer power) {
}
