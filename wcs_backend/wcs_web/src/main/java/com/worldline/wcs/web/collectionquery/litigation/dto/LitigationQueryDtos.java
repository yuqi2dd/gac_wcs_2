package com.worldline.wcs.web.collectionquery.litigation.dto;

import java.util.List;
import java.util.Map;

/**
 * 诉讼案件查询菜单的接口契约集合。
 */
public final class LitigationQueryDtos {

    private LitigationQueryDtos() {
    }

    /**
     * 诉讼案件查询请求，字段名与前端查询表单保持一致。
     */
    public static class LitigationQueryRequest {
        private Integer page;
        private Integer size;
        private String orderBy;
        private String orderSort;
        private String courtName;
        private String courtNameOperator;
        private String caseAcceptedTime;
        private String courtOpentimeFst;
        private String businessPartnerName;
        private String businessPartnerNameOperator;
        private String contractNo;
        private String regionCde;
        private String stateNme;
        private String stateNmeOperator;
        private String cityNme;
        private String cityNmeOperator;
        private String lawsuitSn;
        private String lawsuitSnOperator;
        private String caseNbrFst;
        private String caseNbrFstOperator;
        private String proposalNbr;
        private String proposalNbrOperator;
        private String businessPartnerNbr;
        private String businessPartnerNbrOperator;
        private String agentName;
        private String agentNameOperator;
        private String operatorLawyerName;
        private String operatorLawyerNameOperator;
        private String propertyTypeCde;
        private String signJurisdictionFlag;
        private String residueTotalAmt;
        private String litigaStatus;

        public Integer getPage() { return page; }
        public void setPage(Integer page) { this.page = page; }
        public Integer getSize() { return size; }
        public void setSize(Integer size) { this.size = size; }
        public String getOrderBy() { return orderBy; }
        public void setOrderBy(String orderBy) { this.orderBy = orderBy; }
        public String getOrderSort() { return orderSort; }
        public void setOrderSort(String orderSort) { this.orderSort = orderSort; }
        public String getCourtName() { return courtName; }
        public void setCourtName(String courtName) { this.courtName = courtName; }
        public String getCourtNameOperator() { return courtNameOperator; }
        public void setCourtNameOperator(String courtNameOperator) { this.courtNameOperator = courtNameOperator; }
        public String getCaseAcceptedTime() { return caseAcceptedTime; }
        public void setCaseAcceptedTime(String caseAcceptedTime) { this.caseAcceptedTime = caseAcceptedTime; }
        public String getCourtOpentimeFst() { return courtOpentimeFst; }
        public void setCourtOpentimeFst(String courtOpentimeFst) { this.courtOpentimeFst = courtOpentimeFst; }
        public String getBusinessPartnerName() { return businessPartnerName; }
        public void setBusinessPartnerName(String businessPartnerName) { this.businessPartnerName = businessPartnerName; }
        public String getBusinessPartnerNameOperator() { return businessPartnerNameOperator; }
        public void setBusinessPartnerNameOperator(String businessPartnerNameOperator) { this.businessPartnerNameOperator = businessPartnerNameOperator; }
        public String getContractNo() { return contractNo; }
        public void setContractNo(String contractNo) { this.contractNo = contractNo; }
        public String getRegionCde() { return regionCde; }
        public void setRegionCde(String regionCde) { this.regionCde = regionCde; }
        public String getStateNme() { return stateNme; }
        public void setStateNme(String stateNme) { this.stateNme = stateNme; }
        public String getStateNmeOperator() { return stateNmeOperator; }
        public void setStateNmeOperator(String stateNmeOperator) { this.stateNmeOperator = stateNmeOperator; }
        public String getCityNme() { return cityNme; }
        public void setCityNme(String cityNme) { this.cityNme = cityNme; }
        public String getCityNmeOperator() { return cityNmeOperator; }
        public void setCityNmeOperator(String cityNmeOperator) { this.cityNmeOperator = cityNmeOperator; }
        public String getLawsuitSn() { return lawsuitSn; }
        public void setLawsuitSn(String lawsuitSn) { this.lawsuitSn = lawsuitSn; }
        public String getLawsuitSnOperator() { return lawsuitSnOperator; }
        public void setLawsuitSnOperator(String lawsuitSnOperator) { this.lawsuitSnOperator = lawsuitSnOperator; }
        public String getCaseNbrFst() { return caseNbrFst; }
        public void setCaseNbrFst(String caseNbrFst) { this.caseNbrFst = caseNbrFst; }
        public String getCaseNbrFstOperator() { return caseNbrFstOperator; }
        public void setCaseNbrFstOperator(String caseNbrFstOperator) { this.caseNbrFstOperator = caseNbrFstOperator; }
        public String getProposalNbr() { return proposalNbr; }
        public void setProposalNbr(String proposalNbr) { this.proposalNbr = proposalNbr; }
        public String getProposalNbrOperator() { return proposalNbrOperator; }
        public void setProposalNbrOperator(String proposalNbrOperator) { this.proposalNbrOperator = proposalNbrOperator; }
        public String getBusinessPartnerNbr() { return businessPartnerNbr; }
        public void setBusinessPartnerNbr(String businessPartnerNbr) { this.businessPartnerNbr = businessPartnerNbr; }
        public String getBusinessPartnerNbrOperator() { return businessPartnerNbrOperator; }
        public void setBusinessPartnerNbrOperator(String businessPartnerNbrOperator) { this.businessPartnerNbrOperator = businessPartnerNbrOperator; }
        public String getAgentName() { return agentName; }
        public void setAgentName(String agentName) { this.agentName = agentName; }
        public String getAgentNameOperator() { return agentNameOperator; }
        public void setAgentNameOperator(String agentNameOperator) { this.agentNameOperator = agentNameOperator; }
        public String getOperatorLawyerName() { return operatorLawyerName; }
        public void setOperatorLawyerName(String operatorLawyerName) { this.operatorLawyerName = operatorLawyerName; }
        public String getOperatorLawyerNameOperator() { return operatorLawyerNameOperator; }
        public void setOperatorLawyerNameOperator(String operatorLawyerNameOperator) { this.operatorLawyerNameOperator = operatorLawyerNameOperator; }
        public String getPropertyTypeCde() { return propertyTypeCde; }
        public void setPropertyTypeCde(String propertyTypeCde) { this.propertyTypeCde = propertyTypeCde; }
        public String getSignJurisdictionFlag() { return signJurisdictionFlag; }
        public void setSignJurisdictionFlag(String signJurisdictionFlag) { this.signJurisdictionFlag = signJurisdictionFlag; }
        public String getResidueTotalAmt() { return residueTotalAmt; }
        public void setResidueTotalAmt(String residueTotalAmt) { this.residueTotalAmt = residueTotalAmt; }
        public String getLitigaStatus() { return litigaStatus; }
        public void setLitigaStatus(String litigaStatus) { this.litigaStatus = litigaStatus; }
    }

    /**
     * 诉讼案件查询结果行，对应旧 LitigationCase 结果列，并补充详情跳转所需主键。
     */
    public record LitigationQueryRow(
            String caseId,
            String contractId,
            String businessPartnerName,
            String overdueDD,
            String totalOdAmt,
            String regionName,
            String cityNme,
            String contractNo,
            String writeOffFlag,
            String repossStatus,
            String courtType,
            String courtName,
            String lawStep) {
    }

    public record LitigationQueryResponse(List<LitigationQueryRow> list, long total, int page, int size) {
    }

    public record LitigationQueryOption(String value, String label) {
    }

    public record LitigationQueryOptionsResponse(Map<String, List<LitigationQueryOption>> options) {
    }
}
