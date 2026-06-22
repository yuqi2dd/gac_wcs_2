package com.worldline.wcs.web.tabpage.outsourcinginfo;

public record OutsourcingInfoCurrentDto(
        String currentOutsourcingCompany,
        String commitment,
        String currentHand,
        String placDate,
        String dueDate,
        String placAmount,
        String outsourcingRepresentative,
        String contactPhone,
        String assignOverdueDd,
        String assignPerson) {
}
