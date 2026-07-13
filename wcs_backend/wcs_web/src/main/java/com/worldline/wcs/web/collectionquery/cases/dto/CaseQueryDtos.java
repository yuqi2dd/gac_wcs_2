package com.worldline.wcs.web.collectionquery.cases.dto;

import java.util.List;
import java.util.Map;

/**
 * 催收案件查询页面的接口契约集合。
 */
public final class CaseQueryDtos {

    private CaseQueryDtos() {
    }

    /**
     * 催收案件查询请求，字段名按前端查询表单维护。
     */
    public static class CaseQueryRequest {
        private Integer page;
        private Integer size;
        private String orderBy;
        private String orderSort;
        private String contractNo;
        private String contractNoOperator;
        private String businessPartnerName;
        private String businessPartnerNameOperator;
        private String phoneNbr;
        private String phoneNbrOperator;
        private String vehicleRegNbr;
        private String vehicleRegNbrOperator;
        private String businessPartnerNbr;
        private String businessPartnerNbrOperator;
        private String dealerNme;
        private String dealerNmeOperator;
        private String absFlag;
        private String requestStatusCde;
        private String etStatus;
        private String restructureStatus;
        private String ptpResult;
        private String unPaidRentals;
        private String rentalTerms;
        private String paymentDD;
        private String paymentDDOperator;
        private String overdueDD;
        private String overdueDDOperator;
        private String overdueDD1;
        private String overdueDD1Operator;
        private String regionCde;
        private String stateNme;
        private String stateNmeOperator;
        private String signJurisdictionFlag;
        private String residuePrincipalAmt;
        private String residuePrincipalAmtOperator;
        private String buildingNme;
        private String buildingNmeOperator;
        private String userId;
        private String reasonCode;

        public Integer getPage() { return page; }
        public void setPage(Integer page) { this.page = page; }
        public Integer getSize() { return size; }
        public void setSize(Integer size) { this.size = size; }
        public String getOrderBy() { return orderBy; }
        public void setOrderBy(String orderBy) { this.orderBy = orderBy; }
        public String getOrderSort() { return orderSort; }
        public void setOrderSort(String orderSort) { this.orderSort = orderSort; }
        public String getContractNo() { return contractNo; }
        public void setContractNo(String contractNo) { this.contractNo = contractNo; }
        public String getContractNoOperator() { return contractNoOperator; }
        public void setContractNoOperator(String contractNoOperator) { this.contractNoOperator = contractNoOperator; }
        public String getBusinessPartnerName() { return businessPartnerName; }
        public void setBusinessPartnerName(String businessPartnerName) { this.businessPartnerName = businessPartnerName; }
        public String getBusinessPartnerNameOperator() { return businessPartnerNameOperator; }
        public void setBusinessPartnerNameOperator(String businessPartnerNameOperator) { this.businessPartnerNameOperator = businessPartnerNameOperator; }
        public String getPhoneNbr() { return phoneNbr; }
        public void setPhoneNbr(String phoneNbr) { this.phoneNbr = phoneNbr; }
        public String getPhoneNbrOperator() { return phoneNbrOperator; }
        public void setPhoneNbrOperator(String phoneNbrOperator) { this.phoneNbrOperator = phoneNbrOperator; }
        public String getVehicleRegNbr() { return vehicleRegNbr; }
        public void setVehicleRegNbr(String vehicleRegNbr) { this.vehicleRegNbr = vehicleRegNbr; }
        public String getVehicleRegNbrOperator() { return vehicleRegNbrOperator; }
        public void setVehicleRegNbrOperator(String vehicleRegNbrOperator) { this.vehicleRegNbrOperator = vehicleRegNbrOperator; }
        public String getBusinessPartnerNbr() { return businessPartnerNbr; }
        public void setBusinessPartnerNbr(String businessPartnerNbr) { this.businessPartnerNbr = businessPartnerNbr; }
        public String getBusinessPartnerNbrOperator() { return businessPartnerNbrOperator; }
        public void setBusinessPartnerNbrOperator(String businessPartnerNbrOperator) { this.businessPartnerNbrOperator = businessPartnerNbrOperator; }
        public String getDealerNme() { return dealerNme; }
        public void setDealerNme(String dealerNme) { this.dealerNme = dealerNme; }
        public String getDealerNmeOperator() { return dealerNmeOperator; }
        public void setDealerNmeOperator(String dealerNmeOperator) { this.dealerNmeOperator = dealerNmeOperator; }
        public String getAbsFlag() { return absFlag; }
        public void setAbsFlag(String absFlag) { this.absFlag = absFlag; }
        public String getRequestStatusCde() { return requestStatusCde; }
        public void setRequestStatusCde(String requestStatusCde) { this.requestStatusCde = requestStatusCde; }
        public String getEtStatus() { return etStatus; }
        public void setEtStatus(String etStatus) { this.etStatus = etStatus; }
        public String getRestructureStatus() { return restructureStatus; }
        public void setRestructureStatus(String restructureStatus) { this.restructureStatus = restructureStatus; }
        public String getPtpResult() { return ptpResult; }
        public void setPtpResult(String ptpResult) { this.ptpResult = ptpResult; }
        public String getUnPaidRentals() { return unPaidRentals; }
        public void setUnPaidRentals(String unPaidRentals) { this.unPaidRentals = unPaidRentals; }
        public String getRentalTerms() { return rentalTerms; }
        public void setRentalTerms(String rentalTerms) { this.rentalTerms = rentalTerms; }
        public String getPaymentDD() { return paymentDD; }
        public void setPaymentDD(String paymentDD) { this.paymentDD = paymentDD; }
        public String getPaymentDDOperator() { return paymentDDOperator; }
        public void setPaymentDDOperator(String paymentDDOperator) { this.paymentDDOperator = paymentDDOperator; }
        public String getOverdueDD() { return overdueDD; }
        public void setOverdueDD(String overdueDD) { this.overdueDD = overdueDD; }
        public String getOverdueDDOperator() { return overdueDDOperator; }
        public void setOverdueDDOperator(String overdueDDOperator) { this.overdueDDOperator = overdueDDOperator; }
        public String getOverdueDD1() { return overdueDD1; }
        public void setOverdueDD1(String overdueDD1) { this.overdueDD1 = overdueDD1; }
        public String getOverdueDD1Operator() { return overdueDD1Operator; }
        public void setOverdueDD1Operator(String overdueDD1Operator) { this.overdueDD1Operator = overdueDD1Operator; }
        public String getRegionCde() { return regionCde; }
        public void setRegionCde(String regionCde) { this.regionCde = regionCde; }
        public String getStateNme() { return stateNme; }
        public void setStateNme(String stateNme) { this.stateNme = stateNme; }
        public String getStateNmeOperator() { return stateNmeOperator; }
        public void setStateNmeOperator(String stateNmeOperator) { this.stateNmeOperator = stateNmeOperator; }
        public String getSignJurisdictionFlag() { return signJurisdictionFlag; }
        public void setSignJurisdictionFlag(String signJurisdictionFlag) { this.signJurisdictionFlag = signJurisdictionFlag; }
        public String getResiduePrincipalAmt() { return residuePrincipalAmt; }
        public void setResiduePrincipalAmt(String residuePrincipalAmt) { this.residuePrincipalAmt = residuePrincipalAmt; }
        public String getResiduePrincipalAmtOperator() { return residuePrincipalAmtOperator; }
        public void setResiduePrincipalAmtOperator(String residuePrincipalAmtOperator) { this.residuePrincipalAmtOperator = residuePrincipalAmtOperator; }
        public String getBuildingNme() { return buildingNme; }
        public void setBuildingNme(String buildingNme) { this.buildingNme = buildingNme; }
        public String getBuildingNmeOperator() { return buildingNmeOperator; }
        public void setBuildingNmeOperator(String buildingNmeOperator) { this.buildingNmeOperator = buildingNmeOperator; }
        public String getUserId() { return userId; }
        public void setUserId(String userId) { this.userId = userId; }
        public String getReasonCode() { return reasonCode; }
        public void setReasonCode(String reasonCode) { this.reasonCode = reasonCode; }
    }

    public record CaseQueryRow(
            String caseId,
            String contractId,
            String businessPartnerName,
            String contractNo,
            String jlFlag,
            String overdueDD,
            String totalOdAmt,
            String cityNme,
            String lastCollectionCode,
            String ptpResult,
            String requestStatusDsc,
            String balloonRestructureStatus,
            String outsourceFlag,
            String absFlag,
            String writeOffFlag,
            String lastArchiveRestoreFlag) {
    }

    public record CaseQueryResponse(List<CaseQueryRow> list, long total, int page, int size) {
    }

    public record CaseQueryOption(String value, String label) {
    }

    public record CaseQueryOptionsResponse(Map<String, List<CaseQueryOption>> options) {
    }

    public record CaseRestoreRequest(String caseId, String contractNo, String contractId) {
    }

    public record CaseRestoreResponse(String caseId, String status) {
    }

}
