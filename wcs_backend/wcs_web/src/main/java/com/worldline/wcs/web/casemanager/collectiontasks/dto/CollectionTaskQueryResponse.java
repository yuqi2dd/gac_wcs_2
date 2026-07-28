package com.worldline.wcs.web.casemanager.collectiontasks.dto;

import java.util.List;

/**
 * 任务处理列表查询结果。
 * {@code csUser} 用于控制「导入车辆信息」等专员岗位专属按钮显隐（对齐旧 iscsuser）。
 */
public record CollectionTaskQueryResponse(
        List<CollectionTaskCategoryDto> categories,
        String selectedTaskCategoryId,
        String selectedType,
        List<CollectionTaskListItem> list,
        long total,
        int page,
        int size,
        boolean csUser) {
}
