package com.worldline.wcs.web.outsource.agentcommissioninfo;

import java.util.List;

/**
 * 外包佣金列表行：结算佣金主数据 + 外包公司名称展示字段。
 */
record AgentCommissionInfoDto(
        String seq,
        String agentId,
        String agentName,
        Double commission,
        String commissionMonth,
        Double collectionAmt) {
}

/**
 * 外包佣金分页查询请求。
 *
 * @param page 页码，从 1 开始
 * @param size 每页条数
 * @param agentId 外包公司 ID 精确条件
 * @param agentName 外包公司名称模糊条件；有值时按名称反查 AGENT_ID
 * @param commissionMonth 结算月份（YYYY-MM）
 */
record AgentCommissionInfoQueryRequest(
        Integer page,
        Integer size,
        String agentId,
        String agentName,
        String commissionMonth) {
}

/** 下拉选项。 */
record AgentCommissionInfoOption(String value, String label) {
}

/** 查询页下拉数据。 */
record AgentCommissionInfoOptionsResponse(List<AgentCommissionInfoOption> agents) {
}

/**
 * 外包佣金分页查询结果。
 */
record AgentCommissionInfoQueryResponse(
        List<AgentCommissionInfoDto> items,
        long total,
        int page,
        int size,
        int pages,
        boolean first,
        boolean last) {
}
