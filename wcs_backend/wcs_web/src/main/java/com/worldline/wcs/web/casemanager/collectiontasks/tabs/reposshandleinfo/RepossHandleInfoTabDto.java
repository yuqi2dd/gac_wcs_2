package com.worldline.wcs.web.casemanager.collectiontasks.tabs.reposshandleinfo;

import java.util.List;

public record RepossHandleInfoTabDto(
        BasicInfo basicInfo,
        RepossEntryForm repossEntry,
        RepossProcessForm repossProcess,
        RepossPutForm repossPut,
        Summary summary,
        List<EstimateRow> estimates,
        List<BuyerPriceRow> buyerPrices,
        List<MemoRow> memos,
        List<AttachmentRow> attachments,
        boolean editable,
        Options options) {

    public record BasicInfo(
            String customerName,
            String contractNo,
            String financedAmt,
            String cashDepositAmt,
            String cashDepositPct,
            String rentalTerms,
            String paidTerms,
            String totalPrincipalOut,
            String debtInt,
            String etPenaltyEt,
            String earlyPayoutCharges,
            String chargeAmt,
            String litigationFee,
            String residueTotalAmt,
            String occupation) {
    }

    public record RepossEntryForm(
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

    public record RepossProcessForm(
            String caseId,
            String collectionPart,
            String collectionPartInfo,
            String repossInfoOperator,
            String clinchPrice,
            String highestPrice,
            String carSellTime,
            String sellVehicleDays,
            String daysFromStandardSell,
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
            String distanceAmt,
            String isSeal,
            String handoverWish,
            String signContract,
            String debtExpect,
            String sellDebtAgio,
            String sealPartInfo,
            String violateRegulationInfo,
            String estimateValue) {
    }

    public record RepossPutForm(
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
            String vehicleSituation,
            String signContract,
            String violateRegulationInfo) {
    }

    public record Summary(
            String redBookPrice,
            String averageEstimate,
            String distanceAmt,
            String distancePercent) {
    }

    public record EstimateRow(
            String estimateId,
            String assessCompany,
            String assessPrice,
            String estimateDate,
            String assessRecord,
            String assessMode) {
    }

    public record BuyerPriceRow(
            String buyerPriceId,
            String buyerName,
            String buyerPrice,
            String buyerPhone,
            String buyerPriceDate,
            String buyerPriceMode,
            String buyerPriceModeLabel) {
    }

    public record MemoRow(
            String repossMemoId,
            String memoContent,
            String createTime,
            String operator) {
    }

    public record AttachmentRow(
            String atmtId,
            String atmtType,
            String atmtTypeName,
            String realName,
            String uploadUserId,
            String uploadPosition,
            String uploadTime) {
    }

    public record Options(
            List<Option> carSourceOptions,
            List<Option> idTypeOptions,
            List<Option> parkingStationProOptions,
            List<Option> carHandleModeOptions,
            List<Option> assessModeOptions,
            List<Option> buyerPriceModeOptions,
            List<Option> assessCompanyOptions,
            List<Option> attachmentTypeOptions,
            List<Option> booleanOptions) {
    }

    public record Option(
            String value,
            String label) {
    }
}
