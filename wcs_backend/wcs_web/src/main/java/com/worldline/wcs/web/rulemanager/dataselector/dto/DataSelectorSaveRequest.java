package com.worldline.wcs.web.rulemanager.dataselector.dto;

import java.util.List;

/**
 * 新增/更新请求。
 *
 * @param resultId 模板代码（短信模板 ID 或信函 templateCode）
 * @param resultName 模板名称（写入 ROW_RESULTNAME）
 * @param conditions 按条件名提交的运算符与值；空值列会被忽略
 */
public record DataSelectorSaveRequest(
        String resultId, String resultName, List<ConditionColumnInput> conditions) {}
