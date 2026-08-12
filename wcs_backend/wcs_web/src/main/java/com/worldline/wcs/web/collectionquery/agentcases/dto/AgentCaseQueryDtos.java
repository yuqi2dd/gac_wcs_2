package com.worldline.wcs.web.collectionquery.agentcases.dto;

import java.util.List;
import java.util.Map;

/**
 * 外包查询（AgentCase）菜单的接口契约集合。
 */
public final class AgentCaseQueryDtos {

    private AgentCaseQueryDtos() {
    }

    /**
     * 外包查询请求，字段名与前端查询表单保持一致。
     */
    public static class AgentCaseQueryRequest {
        private Integer page;
        private Integer size;
        private String orderBy;
        private String orderSort;
        private String phoneNbr;
        private String phoneNbrOperator;
        private String customerPhoneNbr;
        private String customerPhoneNbrOperator;
        private String vehicleRegNbr;
        private String vehicleRegNbrOperator;
        private String businessPartnerName;
        private String businessPartnerNameOperator;
        private String contractNo;
        private String contractNoOperator;
        private String agentName;
        private String agentNameOperator;
        private String dueDate;
        private String dueDateOperator;
        private String categoryName;
        private String categoryNameOperator;
        private String requestStatusCde;
        private String etStatus;
        private String balloonRestructureStatus;
        private String ptpResult;
        private String rentalTerms;
        private String rentalTermsOperator;
        private String unPaidRentals;
        private String unPaidRentalsOperator;
        private String regionCde;
        private String paymentDD;
        private String paymentDDOperator;
        private String overdueDD;
        private String overdueDDOperator;
        private String overdueDD1;
        private String overdueDD1Operator;
        private String stateNme;
        private String stateNmeOperator;
        private String totalPaidAmt;
        private String totalPaidAmtOperator;
        private String buildingNme;
        private String buildingNmeOperator;
        private String addressDetail;
        private String addressDetailOperator;

        public Integer getPage() { return page; }
        public void setPage(Integer page) { this.page = page; }
        public Integer getSize() { return size; }
        public void setSize(Integer size) { this.size = size; }
        public String getOrderBy() { return orderBy; }
        public void setOrderBy(String orderBy) { this.orderBy = orderBy; }
        public String getOrderSort() { return orderSort; }
        public void setOrderSort(String orderSort) { this.orderSort = orderSort; }
        public String getPhoneNbr() { return phoneNbr; }
        public void setPhoneNbr(String phoneNbr) { this.phoneNbr = phoneNbr; }
        public String getPhoneNbrOperator() { return phoneNbrOperator; }
        public void setPhoneNbrOperator(String phoneNbrOperator) { this.phoneNbrOperator = phoneNbrOperator; }
        public String getCustomerPhoneNbr() { return customerPhoneNbr; }
        public void setCustomerPhoneNbr(String customerPhoneNbr) { this.customerPhoneNbr = customerPhoneNbr; }
        public String getCustomerPhoneNbrOperator() { return customerPhoneNbrOperator; }
        public void setCustomerPhoneNbrOperator(String customerPhoneNbrOperator) { this.customerPhoneNbrOperator = customerPhoneNbrOperator; }
        public String getVehicleRegNbr() { return vehicleRegNbr; }
        public void setVehicleRegNbr(String vehicleRegNbr) { this.vehicleRegNbr = vehicleRegNbr; }
        public String getVehicleRegNbrOperator() { return vehicleRegNbrOperator; }
        public void setVehicleRegNbrOperator(String vehicleRegNbrOperator) { this.vehicleRegNbrOperator = vehicleRegNbrOperator; }
        public String getBusinessPartnerName() { return businessPartnerName; }
        public void setBusinessPartnerName(String businessPartnerName) { this.businessPartnerName = businessPartnerName; }
        public String getBusinessPartnerNameOperator() { return businessPartnerNameOperator; }
        public void setBusinessPartnerNameOperator(String businessPartnerNameOperator) { this.businessPartnerNameOperator = businessPartnerNameOperator; }
        public String getContractNo() { return contractNo; }
        public void setContractNo(String contractNo) { this.contractNo = contractNo; }
        public String getContractNoOperator() { return contractNoOperator; }
        public void setContractNoOperator(String contractNoOperator) { this.contractNoOperator = contractNoOperator; }
        public String getAgentName() { return agentName; }
        public void setAgentName(String agentName) { this.agentName = agentName; }
        public String getAgentNameOperator() { return agentNameOperator; }
        public void setAgentNameOperator(String agentNameOperator) { this.agentNameOperator = agentNameOperator; }
        public String getDueDate() { return dueDate; }
        public void setDueDate(String dueDate) { this.dueDate = dueDate; }
        public String getDueDateOperator() { return dueDateOperator; }
        public void setDueDateOperator(String dueDateOperator) { this.dueDateOperator = dueDateOperator; }
        public String getCategoryName() { return categoryName; }
        public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
        public String getCategoryNameOperator() { return categoryNameOperator; }
        public void setCategoryNameOperator(String categoryNameOperator) { this.categoryNameOperator = categoryNameOperator; }
        public String getRequestStatusCde() { return requestStatusCde; }
        public void setRequestStatusCde(String requestStatusCde) { this.requestStatusCde = requestStatusCde; }
        public String getEtStatus() { return etStatus; }
        public void setEtStatus(String etStatus) { this.etStatus = etStatus; }
        public String getBalloonRestructureStatus() { return balloonRestructureStatus; }
        public void setBalloonRestructureStatus(String balloonRestructureStatus) { this.balloonRestructureStatus = balloonRestructureStatus; }
        public String getPtpResult() { return ptpResult; }
        public void setPtpResult(String ptpResult) { this.ptpResult = ptpResult; }
        public String getRentalTerms() { return rentalTerms; }
        public void setRentalTerms(String rentalTerms) { this.rentalTerms = rentalTerms; }
        public String getRentalTermsOperator() { return rentalTermsOperator; }
        public void setRentalTermsOperator(String rentalTermsOperator) { this.rentalTermsOperator = rentalTermsOperator; }
        public String getUnPaidRentals() { return unPaidRentals; }
        public void setUnPaidRentals(String unPaidRentals) { this.unPaidRentals = unPaidRentals; }
        public String getUnPaidRentalsOperator() { return unPaidRentalsOperator; }
        public void setUnPaidRentalsOperator(String unPaidRentalsOperator) { this.unPaidRentalsOperator = unPaidRentalsOperator; }
        public String getRegionCde() { return regionCde; }
        public void setRegionCde(String regionCde) { this.regionCde = regionCde; }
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
        public String getStateNme() { return stateNme; }
        public void setStateNme(String stateNme) { this.stateNme = stateNme; }
        public String getStateNmeOperator() { return stateNmeOperator; }
        public void setStateNmeOperator(String stateNmeOperator) { this.stateNmeOperator = stateNmeOperator; }
        public String getTotalPaidAmt() { return totalPaidAmt; }
        public void setTotalPaidAmt(String totalPaidAmt) { this.totalPaidAmt = totalPaidAmt; }
        public String getTotalPaidAmtOperator() { return totalPaidAmtOperator; }
        public void setTotalPaidAmtOperator(String totalPaidAmtOperator) { this.totalPaidAmtOperator = totalPaidAmtOperator; }
        public String getBuildingNme() { return buildingNme; }
        public void setBuildingNme(String buildingNme) { this.buildingNme = buildingNme; }
        public String getBuildingNmeOperator() { return buildingNmeOperator; }
        public void setBuildingNmeOperator(String buildingNmeOperator) { this.buildingNmeOperator = buildingNmeOperator; }
        public String getAddressDetail() { return addressDetail; }
        public void setAddressDetail(String addressDetail) { this.addressDetail = addressDetail; }
        public String getAddressDetailOperator() { return addressDetailOperator; }
        public void setAddressDetailOperator(String addressDetailOperator) { this.addressDetailOperator = addressDetailOperator; }
    }

    /**
     * 外包查询结果行，对应旧 AgentCase.resultSQL 列。
     */
    public record AgentCaseQueryRow(
            String taskId,
            String caseId,
            String contractId,
            String regionName,
            String cityNme,
            String stateNme,
            String businessPartnerName,
            String contractNo,
            String overdueDD,
            String totalOdAmt,
            String agentName,
            String hand,
            String placDate,
            String dueDate,
            String placAmount,
            String litigaFlag,
            String writeOffFlag,
            String strawbuyerName,
            String taskCategoryNameCn,
            String riskLevel,
            String fraudCode) {
    }

    public record AgentCaseQueryResponse(List<AgentCaseQueryRow> list, long total, int page, int size) {
    }

    public record AgentCaseQueryOption(String value, String label) {
    }

    public record AgentCaseQueryOptionsResponse(Map<String, List<AgentCaseQueryOption>> options) {
    }
}
