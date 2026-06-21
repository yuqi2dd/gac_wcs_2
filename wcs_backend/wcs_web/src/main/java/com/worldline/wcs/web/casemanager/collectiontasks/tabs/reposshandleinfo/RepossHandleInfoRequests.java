package com.worldline.wcs.web.casemanager.collectiontasks.tabs.reposshandleinfo;

public final class RepossHandleInfoRequests {

    private RepossHandleInfoRequests() {
    }

    public record SaveRepossEntryRequest(
            String caseId,
            String vehicleRegNbr,
            String carStyle,
            String vinNbr,
            String color,
            String carInfoMainId,
            String carEngineNbr,
            String carSource,
            String signDate,
            String keliometer,
            String carPrice,
            String idType,
            String quantityKey,
            String keyManager,
            String keyManagerPhone,
            String parkingFees,
            String repossPerson,
            String parkingLocation,
            String parkingCity,
            String parkingStationPro,
            String parkingStationInfo,
            String repossDate,
            String repossDays,
            String carSituation,
            String custRemainGoods) {
    }

    public record SaveRepossProcessRequest(
            String caseId,
            String collectionPart,
            String collectionPartInfo,
            String repossInfoOperator,
            String clinchPrice,
            String carSellTime,
            String carHandleMode,
            String carPutTime,
            String dischargeMode,
            String buyerName,
            String buyerPhone,
            String buyerId,
            String buyerWorkUnit,
            String reduceFees,
            String reduceInt,
            String writeOffInt,
            String writeOffBalance,
            String isSeal,
            String handoverWish,
            String signContract,
            String debtExpect,
            String sellDebtAgio,
            String sealPartInfo,
            String violateRegulationInfo,
            String estimateValue) {
    }

    public record SaveRepossPutRequest(
            String caseId,
            String takerName,
            String takerId,
            String takerPhone,
            String approver,
            String stopStation,
            String vehicleKeyQuantity,
            String keyStation,
            String vehicleColor,
            String kilometer,
            String vehicleSituation) {
    }

    public record SaveEstimateRequest(
            String caseId,
            String assessCompany,
            String assessPrice,
            String estimateDate,
            String assessRecord,
            String assessMode) {
    }

    public record SaveBuyerPriceRequest(
            String caseId,
            String buyerName,
            String buyerPrice,
            String buyerPhone,
            String buyerPriceDate,
            String buyerPriceMode) {
    }

    public record SaveMemoRequest(
            String caseId,
            String repossMemo) {
    }
}
