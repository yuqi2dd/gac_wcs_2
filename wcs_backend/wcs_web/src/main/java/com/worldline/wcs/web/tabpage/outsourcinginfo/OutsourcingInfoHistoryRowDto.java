package com.worldline.wcs.web.tabpage.outsourcinginfo;

public record OutsourcingInfoHistoryRowDto(
        String company,
        String commitment,
        String hand,
        String placDate,
        String dueDate,
        String placAmount,
        String assignOverdueDd,
        String assignPerson) {
}
