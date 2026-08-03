package com.worldline.wcs.web.outsource.caseexport;

import java.util.List;

/**
 * 外包案件导出接口契约。
 * 覆盖查询条件、分页结果、下拉选项与导出入参。
 */
public final class CaseExportDtos {

    private CaseExportDtos() {
    }

    /**
     * 下拉选项。
     *
     * @param value 选项值
     * @param label 展示文案
     */
    public record OptionItem(String value, String label) {
    }

    /**
     * 页面初始化数据：下拉项与当前用户/岗位（用于区域权限与只读回填）。
     *
     * @param agents 外包公司
     * @param taskCategories 任务队列
     * @param regions 当前用户可管区域（已剔除未分配区域）
     * @param userId 当前用户
     * @param positionId 当前岗位
     */
    public record InitResponse(
            List<OptionItem> agents,
            List<OptionItem> taskCategories,
            List<OptionItem> regions,
            String userId,
            String positionId) {
    }

    /**
     * 查询/导出共用筛选条件。
     * 操作符字段与旧 OP_* 语义一致：= / like / in / &lt;= / &gt;=。
     */
    public static class CaseExportQueryRequest {
        private Integer page;
        private Integer size;
        private String orderBy;
        private String orderSort;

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
    }

    /**
     * 列表行。taskId/caseId 供勾选导出；其余字段对应旧结果列（从 index 2 起展示）。
     */
    public record CaseExportRow(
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
            String taskCategoryNameCn) {
    }

    /**
     * 分页查询响应。
     */
    public record CaseExportQueryResponse(
            List<CaseExportRow> list,
            long total,
            int page,
            int size) {
    }

    /**
     * 导出请求：selected/page 使用 caseIds；all 时按筛选条件重新取全部案件。
     *
     * @param selectMode selected | page | all
     * @param caseIds 勾选或本页案件 ID
     * @param query 与列表相同的筛选条件（selectMode=all 时必用）
     */
    public static class CaseExportExportRequest {
        private String selectMode;
        private List<String> caseIds;
        private CaseExportQueryRequest query;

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

        public CaseExportQueryRequest getQuery() {
            return query;
        }

        public void setQuery(CaseExportQueryRequest query) {
            this.query = query;
        }
    }
}
