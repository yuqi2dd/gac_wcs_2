package com.worldline.wcs.web.outsource.commissionrate;

import java.util.List;

/**
 * 佣金计算基数设定接口 DTO。
 */
record CommissionRateDto(
        String id,
        String agentId,
        String agentName,
        String placType,
        String placTypeLabel,
        Integer overdueMin,
        Integer overdueMax,
        Integer repossMin,
        Integer repossMax,
        Double commissionRate) {
}

/**
 * 下拉选项：value 为编码，label 为展示文案。
 */
record CommissionRateOption(String value, String label) {
}

/**
 * 分页查询结果。
 */
record CommissionRateQueryResponse(
        List<CommissionRateDto> items,
        long total,
        int page,
        int size,
        int pages,
        boolean first,
        boolean last) {
}

/**
 * 详情查询结果。
 */
record CommissionRateViewResponse(CommissionRateDto record) {
}

/**
 * 新增/编辑页前置数据：外包公司与外包类型下拉。
 */
record CommissionRatePreAddResponse(
        List<CommissionRateOption> agents,
        List<CommissionRateOption> placTypes) {
}

/**
 * 新增/更新请求体。
 */
record CommissionRateSaveRequest(
        String id,
        String agentId,
        String placType,
        Integer overdueMin,
        Integer overdueMax,
        Integer repossMin,
        Integer repossMax,
        Double commissionRate) {
}

/**
 * 删除请求体。
 */
record CommissionRateDeleteRequest(String id) {
}

/**
 * Excel 导入结果：success 表示是否完成全量替换；messages 为行级或汇总提示。
 */
record CommissionRateImportResult(boolean success, List<String> messages) {
}
