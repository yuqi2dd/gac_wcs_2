package com.worldline.wcs.web.casemanager.collectiontasks.tabs.caseflag;

public record CaseFlagTabDto(
        CaseFlagAddressSection homeAddress,
        CaseFlagAddressSection unitAddress,
        String fraudCode,
        String clientGroupCode,
        String strawBuyer,
        String fieldFlag,
        String vehicleFlag,
        String gpsFlag,
        String collectionPauseFlag,
        String signJurisdictionFlag,
        String ncaWriteoffFlag,
        String manualRiskFlag,
        String lostContactFlag,
        String litigaFlag,
        String mortageFlag) {

    public record CaseFlagAddressSection(
            String borrower,
            String coborrower,
            String guarantor) {
    }
}
