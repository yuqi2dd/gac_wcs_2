package com.worldline.wcs.web.collectionquery.tasks.dto;

import java.util.List;
import java.util.Map;

/**
 * 催收任务查询菜单使用的请求与响应 DTO。
 */
public final class TaskQueryDtos {

    private TaskQueryDtos() {
    }

    /**
     * 查询条件沿用旧 JSP 字段语义，避免前端再次做字段翻译。
     */
    public static class TaskQueryRequest {

        private Integer page;
        private Integer size;
        private String phoneNbr;
        private String phoneNbrOperator;
        private String vehicleRegNbr;
        private String vehicleRegNbrOperator;
        private String businessPartnerName;
        private String businessPartnerNameOperator;
        private String businessPartnerNbr;
        private String businessPartnerNbrOperator;
        private String occupationDsc;
        private String occupationDscOperator;
        private String dealerNme;
        private String dealerNmeOperator;
        private String contractNo;
        private String contractNoOperator;
        private String taskCategoryId;
        private String requestStatusCde;
        private String etStatus;
        private String restructureStatus;
        private String ptpResult;
        private String rentalTerms;
        private String rentalTermsOperator;
        private String financedAmt;
        private String financedAmtOperator;
        private String unPaidRentals;
        private String unPaidRentalsOperator;
        private String paymentDD;
        private String paymentDDOperator;
        private String overdueDD;
        private String overdueDDOperator;
        private String overdueDD1;
        private String overdueDD1Operator;
        private String regionCde;
        private String stateNme;
        private String stateNmeOperator;
        private String cityNme;
        private String cityNmeOperator;
        private String absFlag;
        private String signJurisdictionFlag;
        private String orderBy;
        private String orderSort;

        public Integer getPage() {
            return page;
        }

        public void setPage(Integer page) {
            this.page = page;
        }

        public Integer getSize() {
            return size;
        }

        public void setSize(Integer size) {
            this.size = size;
        }

        public String getPhoneNbr() {
            return phoneNbr;
        }

        public void setPhoneNbr(String phoneNbr) {
            this.phoneNbr = phoneNbr;
        }

        public String getPhoneNbrOperator() {
            return phoneNbrOperator;
        }

        public void setPhoneNbrOperator(String phoneNbrOperator) {
            this.phoneNbrOperator = phoneNbrOperator;
        }

        public String getVehicleRegNbr() {
            return vehicleRegNbr;
        }

        public void setVehicleRegNbr(String vehicleRegNbr) {
            this.vehicleRegNbr = vehicleRegNbr;
        }

        public String getVehicleRegNbrOperator() {
            return vehicleRegNbrOperator;
        }

        public void setVehicleRegNbrOperator(String vehicleRegNbrOperator) {
            this.vehicleRegNbrOperator = vehicleRegNbrOperator;
        }

        public String getBusinessPartnerName() {
            return businessPartnerName;
        }

        public void setBusinessPartnerName(String businessPartnerName) {
            this.businessPartnerName = businessPartnerName;
        }

        public String getBusinessPartnerNameOperator() {
            return businessPartnerNameOperator;
        }

        public void setBusinessPartnerNameOperator(String businessPartnerNameOperator) {
            this.businessPartnerNameOperator = businessPartnerNameOperator;
        }

        public String getBusinessPartnerNbr() {
            return businessPartnerNbr;
        }

        public void setBusinessPartnerNbr(String businessPartnerNbr) {
            this.businessPartnerNbr = businessPartnerNbr;
        }

        public String getBusinessPartnerNbrOperator() {
            return businessPartnerNbrOperator;
        }

        public void setBusinessPartnerNbrOperator(String businessPartnerNbrOperator) {
            this.businessPartnerNbrOperator = businessPartnerNbrOperator;
        }

        public String getOccupationDsc() {
            return occupationDsc;
        }

        public void setOccupationDsc(String occupationDsc) {
            this.occupationDsc = occupationDsc;
        }

        public String getOccupationDscOperator() {
            return occupationDscOperator;
        }

        public void setOccupationDscOperator(String occupationDscOperator) {
            this.occupationDscOperator = occupationDscOperator;
        }

        public String getDealerNme() {
            return dealerNme;
        }

        public void setDealerNme(String dealerNme) {
            this.dealerNme = dealerNme;
        }

        public String getDealerNmeOperator() {
            return dealerNmeOperator;
        }

        public void setDealerNmeOperator(String dealerNmeOperator) {
            this.dealerNmeOperator = dealerNmeOperator;
        }

        public String getContractNo() {
            return contractNo;
        }

        public void setContractNo(String contractNo) {
            this.contractNo = contractNo;
        }

        public String getContractNoOperator() {
            return contractNoOperator;
        }

        public void setContractNoOperator(String contractNoOperator) {
            this.contractNoOperator = contractNoOperator;
        }

        public String getTaskCategoryId() {
            return taskCategoryId;
        }

        public void setTaskCategoryId(String taskCategoryId) {
            this.taskCategoryId = taskCategoryId;
        }

        public String getRequestStatusCde() {
            return requestStatusCde;
        }

        public void setRequestStatusCde(String requestStatusCde) {
            this.requestStatusCde = requestStatusCde;
        }

        public String getEtStatus() {
            return etStatus;
        }

        public void setEtStatus(String etStatus) {
            this.etStatus = etStatus;
        }

        public String getRestructureStatus() {
            return restructureStatus;
        }

        public void setRestructureStatus(String restructureStatus) {
            this.restructureStatus = restructureStatus;
        }

        public String getPtpResult() {
            return ptpResult;
        }

        public void setPtpResult(String ptpResult) {
            this.ptpResult = ptpResult;
        }

        public String getRentalTerms() {
            return rentalTerms;
        }

        public void setRentalTerms(String rentalTerms) {
            this.rentalTerms = rentalTerms;
        }

        public String getRentalTermsOperator() {
            return rentalTermsOperator;
        }

        public void setRentalTermsOperator(String rentalTermsOperator) {
            this.rentalTermsOperator = rentalTermsOperator;
        }

        public String getFinancedAmt() {
            return financedAmt;
        }

        public void setFinancedAmt(String financedAmt) {
            this.financedAmt = financedAmt;
        }

        public String getFinancedAmtOperator() {
            return financedAmtOperator;
        }

        public void setFinancedAmtOperator(String financedAmtOperator) {
            this.financedAmtOperator = financedAmtOperator;
        }

        public String getUnPaidRentals() {
            return unPaidRentals;
        }

        public void setUnPaidRentals(String unPaidRentals) {
            this.unPaidRentals = unPaidRentals;
        }

        public String getUnPaidRentalsOperator() {
            return unPaidRentalsOperator;
        }

        public void setUnPaidRentalsOperator(String unPaidRentalsOperator) {
            this.unPaidRentalsOperator = unPaidRentalsOperator;
        }

        public String getPaymentDD() {
            return paymentDD;
        }

        public void setPaymentDD(String paymentDD) {
            this.paymentDD = paymentDD;
        }

        public String getPaymentDDOperator() {
            return paymentDDOperator;
        }

        public void setPaymentDDOperator(String paymentDDOperator) {
            this.paymentDDOperator = paymentDDOperator;
        }

        public String getOverdueDD() {
            return overdueDD;
        }

        public void setOverdueDD(String overdueDD) {
            this.overdueDD = overdueDD;
        }

        public String getOverdueDDOperator() {
            return overdueDDOperator;
        }

        public void setOverdueDDOperator(String overdueDDOperator) {
            this.overdueDDOperator = overdueDDOperator;
        }

        public String getOverdueDD1() {
            return overdueDD1;
        }

        public void setOverdueDD1(String overdueDD1) {
            this.overdueDD1 = overdueDD1;
        }

        public String getOverdueDD1Operator() {
            return overdueDD1Operator;
        }

        public void setOverdueDD1Operator(String overdueDD1Operator) {
            this.overdueDD1Operator = overdueDD1Operator;
        }

        public String getRegionCde() {
            return regionCde;
        }

        public void setRegionCde(String regionCde) {
            this.regionCde = regionCde;
        }

        public String getStateNme() {
            return stateNme;
        }

        public void setStateNme(String stateNme) {
            this.stateNme = stateNme;
        }

        public String getStateNmeOperator() {
            return stateNmeOperator;
        }

        public void setStateNmeOperator(String stateNmeOperator) {
            this.stateNmeOperator = stateNmeOperator;
        }

        public String getCityNme() {
            return cityNme;
        }

        public void setCityNme(String cityNme) {
            this.cityNme = cityNme;
        }

        public String getCityNmeOperator() {
            return cityNmeOperator;
        }

        public void setCityNmeOperator(String cityNmeOperator) {
            this.cityNmeOperator = cityNmeOperator;
        }

        public String getAbsFlag() {
            return absFlag;
        }

        public void setAbsFlag(String absFlag) {
            this.absFlag = absFlag;
        }

        public String getSignJurisdictionFlag() {
            return signJurisdictionFlag;
        }

        public void setSignJurisdictionFlag(String signJurisdictionFlag) {
            this.signJurisdictionFlag = signJurisdictionFlag;
        }

        public String getOrderBy() {
            return orderBy;
        }

        public void setOrderBy(String orderBy) {
            this.orderBy = orderBy;
        }

        public String getOrderSort() {
            return orderSort;
        }

        public void setOrderSort(String orderSort) {
            this.orderSort = orderSort;
        }
    }

    public record TaskQueryOption(String value, String label, String labelEn) {
    }

    public record TaskQueryRow(
            String taskId,
            String caseId,
            String contractId,
            String stateNme,
            String cityNme,
            String overdueDD,
            String businessPartnerName,
            String financedAmt,
            String odPricipalAmt,
            String residueTotalAmt,
            String dealerNme,
            String financialProductNme,
            String assetModelDsc,
            String cashDepositPct,
            String contractNo,
            String appointDate,
            String lastCollectionCode,
            String lastCollectionTime,
            String taskCategoryName,
            String ptpResult,
            String status,
            String occupationDsc,
            String repossStatus,
            String writeOffFlag,
            String outsourceFlag,
            String absFlag,
            String taskCategoryId,
            String assignType) {
    }

    public record TaskQueryResponse(
            List<TaskQueryRow> list,
            long total,
            int page,
            int size) {
    }

    public record TaskQueryOptionsResponse(
            Map<String, List<TaskQueryOption>> options) {
    }

    public record TaskCustomerExportRequest(
            List<String> contractNos) {
    }

    public record TaskParallelOptionsResponse(
            List<TaskQueryOption> stages,
            String selectedStage,
            List<TaskQueryOption> categories,
            String selectedTaskCategoryId,
            List<TaskQueryOption> positions,
            String selectedPositionId,
            List<TaskQueryOption> users) {
    }

    public static class TaskParallelRequest {

        private List<String> taskIds;
        private String stage;
        private String targetTaskCategoryId;
        private String targetPositionId;
        private String targetUserId;
        private String memo;

        public List<String> getTaskIds() {
            return taskIds;
        }

        public void setTaskIds(List<String> taskIds) {
            this.taskIds = taskIds;
        }

        public String getStage() {
            return stage;
        }

        public void setStage(String stage) {
            this.stage = stage;
        }

        public String getTargetTaskCategoryId() {
            return targetTaskCategoryId;
        }

        public void setTargetTaskCategoryId(String targetTaskCategoryId) {
            this.targetTaskCategoryId = targetTaskCategoryId;
        }

        public String getTargetPositionId() {
            return targetPositionId;
        }

        public void setTargetPositionId(String targetPositionId) {
            this.targetPositionId = targetPositionId;
        }

        public String getTargetUserId() {
            return targetUserId;
        }

        public void setTargetUserId(String targetUserId) {
            this.targetUserId = targetUserId;
        }

        public String getMemo() {
            return memo;
        }

        public void setMemo(String memo) {
            this.memo = memo;
        }
    }

    public record TaskParallelFailureRow(
            String contractNo,
            String cityNme,
            String currentTaskCategoryName,
            String reason) {
    }

    public record TaskParallelResponse(
            int successCount,
            int failCount,
            List<TaskParallelFailureRow> failRows) {
    }
}
