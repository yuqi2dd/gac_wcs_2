package com.worldline.wcs.web.outsource.casedefer.dto;

import java.util.List;
import java.util.Map;

/**
 * 外包延案菜单前后端契约。
 */
public final class CaseDeferDtos {

    private CaseDeferDtos() {
    }

    /** 下拉选项。 */
    public record OptionItem(String value, String label) {
    }

    /**
     * 页面初始化数据：当前用户岗位、不可选区域、枚举选项。
     */
    public record OptionsResponse(
            String userId,
            String positionId,
            List<String> excludedRegionCodes,
            Map<String, List<OptionItem>> options) {
    }

    /**
     * 列表查询请求。区域代码必填；用户与岗位由服务端取当前登录上下文，禁止前端伪造。
     */
    public static class QueryRequest {
        private Integer page;
        private Integer size;
        private String agentId;
        private String taskCategoryId;
        private String dueDate1;
        private String dueDate1Operator;
        private String dueDate2;
        private String dueDate2Operator;
        private String caseId;
        private String vehicleRegNbr;
        private String vehicleRegNbrOperator;
        private String businessPartnerName;
        private String businessPartnerNameOperator;
        private String contractNo;
        private String contractNoOperator;
        private String cityNme;
        private String cityNmeOperator;
        private String stateNme;
        private String stateNmeOperator;
        private String regionCde;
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

        public String getAgentId() {
            return agentId;
        }

        public void setAgentId(String agentId) {
            this.agentId = agentId;
        }

        public String getTaskCategoryId() {
            return taskCategoryId;
        }

        public void setTaskCategoryId(String taskCategoryId) {
            this.taskCategoryId = taskCategoryId;
        }

        public String getDueDate1() {
            return dueDate1;
        }

        public void setDueDate1(String dueDate1) {
            this.dueDate1 = dueDate1;
        }

        public String getDueDate1Operator() {
            return dueDate1Operator;
        }

        public void setDueDate1Operator(String dueDate1Operator) {
            this.dueDate1Operator = dueDate1Operator;
        }

        public String getDueDate2() {
            return dueDate2;
        }

        public void setDueDate2(String dueDate2) {
            this.dueDate2 = dueDate2;
        }

        public String getDueDate2Operator() {
            return dueDate2Operator;
        }

        public void setDueDate2Operator(String dueDate2Operator) {
            this.dueDate2Operator = dueDate2Operator;
        }

        public String getCaseId() {
            return caseId;
        }

        public void setCaseId(String caseId) {
            this.caseId = caseId;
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

        public String getRegionCde() {
            return regionCde;
        }

        public void setRegionCde(String regionCde) {
            this.regionCde = regionCde;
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

    /** 列表行；onWay=true 表示已有在途延案申请，不可再选。 */
    public record CaseDeferRow(
            String taskId,
            String caseId,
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
            String taskCategoryName,
            boolean onWay) {
    }

    public record QueryResponse(List<CaseDeferRow> list, long total, int page, int size) {
    }

    /**
     * 延案校验/申请公共字段。
     * selectMode=selected 使用 caseIds；selectMode=all 按 query 重新取全部可申请案件。
     */
    public static class SelectionRequest {
        private String selectMode;
        private List<String> caseIds;
        private String prolongDate;
        private QueryRequest query;

        public String getSelectMode() {
            return selectMode;
        }

        public void setSelectMode(String selectMode) {
            this.selectMode = selectMode;
        }

        public List<String> getCaseIds() {
            return caseIds;
        }

        public void setCaseIds(List<String> caseIds) {
            this.caseIds = caseIds;
        }

        public String getProlongDate() {
            return prolongDate;
        }

        public void setProlongDate(String prolongDate) {
            this.prolongDate = prolongDate;
        }

        public QueryRequest getQuery() {
            return query;
        }

        public void setQuery(QueryRequest query) {
            this.query = query;
        }
    }

    /** CheckDefer 结果：passed=true 时可进入申请弹窗。 */
    public record CheckResponse(boolean passed, String message) {
    }

    /** PreApply：复核人列表与延案日期回显。 */
    public record PreApplyResponse(
            String prolongDate,
            List<String> caseIds,
            List<OptionItem> approvers) {
    }

    /** Apply 请求。 */
    public static class ApplyRequest {
        private String selectMode;
        private List<String> caseIds;
        private String prolongDate;
        private String approver;
        private String deferReason;
        private QueryRequest query;

        public String getSelectMode() {
            return selectMode;
        }

        public void setSelectMode(String selectMode) {
            this.selectMode = selectMode;
        }

        public List<String> getCaseIds() {
            return caseIds;
        }

        public void setCaseIds(List<String> caseIds) {
            this.caseIds = caseIds;
        }

        public String getProlongDate() {
            return prolongDate;
        }

        public void setProlongDate(String prolongDate) {
            this.prolongDate = prolongDate;
        }

        public String getApprover() {
            return approver;
        }

        public void setApprover(String approver) {
            this.approver = approver;
        }

        public String getDeferReason() {
            return deferReason;
        }

        public void setDeferReason(String deferReason) {
            this.deferReason = deferReason;
        }

        public QueryRequest getQuery() {
            return query;
        }

        public void setQuery(QueryRequest query) {
            this.query = query;
        }
    }

    public record ApplyResponse(int appliedCount) {
    }
}
