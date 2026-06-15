package com.worldline.wcs.web.bizparameters.agentrate;

import java.math.BigDecimal;
import java.util.List;

record AgentRateDto(
        String agentId,
        String agentName,
        BigDecimal rateFirst,
        BigDecimal rateSecond,
        BigDecimal rateThird,
        BigDecimal rateFour,
        BigDecimal rateFive,
        BigDecimal rateSix,
        BigDecimal rateSeven,
        BigDecimal rateEight) {
}

record AgentRateOption(
        String value,
        String label) {
}

record AgentRateQueryResponse(
        List<AgentRateDto> items,
        long total,
        int page,
        int size,
        int pages,
        boolean first,
        boolean last) {
}

record AgentRateViewResponse(AgentRateDto record) {
}

record AgentRatePreAddResponse(List<AgentRateOption> agents) {
}

record AgentRateSaveRequest(
        String agentId,
        BigDecimal rateFirst,
        BigDecimal rateSecond,
        BigDecimal rateThird,
        BigDecimal rateFour,
        BigDecimal rateFive,
        BigDecimal rateSix,
        BigDecimal rateSeven,
        BigDecimal rateEight) {
}

record AgentRateDeleteRequest(String agentId) {
}
