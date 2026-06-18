package com.worldline.wcs.web.system.base.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record LegacyUserDto(
        String userId,
        String employeeNum,
        String employeeIdNum,
        String userNameCn,
        String userNameEn,
        String salaryClass,
        String employeeOutName,
        String phoneNum,
        String phoneExtNum,
        LocalDate joinDate,
        LocalDate dimissionDate,
        String nativePlace,
        String kpiResult,
        String mlId,
        Integer loginS,
        Integer loginE,
        LocalDate pwdDteS,
        LocalDate pwdDteE,
        String haltCode,
        String haltReason,
        LocalDateTime haltDate,
        LocalDateTime lstLoginTime,
        LocalDateTime createTime,
        LocalDateTime updateTime,
        String memo) {
}
