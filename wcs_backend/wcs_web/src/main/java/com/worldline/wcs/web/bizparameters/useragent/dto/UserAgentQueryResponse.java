package com.worldline.wcs.web.bizparameters.useragent.dto;

import java.util.List;

/**
 * 催收员坐席映射分页查询结果。
 */
public record UserAgentQueryResponse(
        List<UserAgentDto> items,
        long total,
        int page,
        int size,
        int pages,
        boolean first,
        boolean last) {
}
