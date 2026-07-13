package com.worldline.wcs.web.collectionquery.contracts.dto;

import java.util.List;
import java.util.Map;

/**
 * 合同查询菜单的前后端接口契约集合。
 */
public final class ContractQueryDtos {

    private ContractQueryDtos() {
    }

    /**
     * 合同查询请求，字段名与前端查询表单保持一致。
     */
    public static class ContractQueryRequest {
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
        private String cityCde;
        private String proposalNbr;
        private String proposalNbrOperator;
        private String idCardCde;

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
        public String getCityCde() { return cityCde; }
        public void setCityCde(String cityCde) { this.cityCde = cityCde; }
        public String getProposalNbr() { return proposalNbr; }
        public void setProposalNbr(String proposalNbr) { this.proposalNbr = proposalNbr; }
        public String getProposalNbrOperator() { return proposalNbrOperator; }
        public void setProposalNbrOperator(String proposalNbrOperator) { this.proposalNbrOperator = proposalNbrOperator; }
        public String getIdCardCde() { return idCardCde; }
        public void setIdCardCde(String idCardCde) { this.idCardCde = idCardCde; }
    }

    /**
     * 合同查询列表行。
     */
    public record ContractQueryRow(
            String contractId,
            String contractNo,
            String businessPartnerName,
            String requestStatusDesc,
            String financialProductName,
            String outsourceFlag,
            String absFlag,
            String writeOffFlag) {
    }

    /**
     * 合同查询分页结果。
     */
    public record ContractQueryResponse(List<ContractQueryRow> list, long total, int page, int size) {
    }

    /**
     * 下拉项。
     */
    public record ContractQueryOption(String value, String label) {
    }

    /**
     * 页面所有下拉项分组。
     */
    public record ContractQueryOptionsResponse(Map<String, List<ContractQueryOption>> options) {
    }

    /**
     * 合同详情标头信息。
     */
    public record ContractDetailSummary(
            String contractId,
            String contractNo,
            String contractStatus,
            String financialProductName,
            String contractStartDate,
            String contractEndDate,
            String contractCreationDate,
            String financedAmt,
            String contractTerm,
            String cashDepositPct,
            String interestRate,
            String residualTotalAmt,
            String settledAmt,
            String overdueAmt,
            String rentalAmt,
            String overdueInterest,
            String odPenalty,
            String paymentDD,
            String totalOdAmt,
            String lastPayment,
            String lastPayDate,
            String overdueDd,
            String currentTermOverdueDays,
            String stateName,
            String cityName) {
    }

    /**
     * 还款账号行，敏感字段由前端按合同维度统一做脱敏查看控制。
     */
    public record PaymentAccountRow(
            String repaymentPerson,
            String accountNo,
            String bankName,
            String branchName) {
    }

    /**
     * 合同详情响应。
     */
    public record ContractDetailResponse(
            ContractDetailSummary summary,
            List<PaymentAccountRow> paymentAccounts) {
    }
}
