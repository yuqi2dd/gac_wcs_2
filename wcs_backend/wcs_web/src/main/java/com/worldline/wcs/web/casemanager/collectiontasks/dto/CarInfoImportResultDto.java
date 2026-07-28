package com.worldline.wcs.web.casemanager.collectiontasks.dto;

import java.util.List;

/**
 * 车辆信息导入结果，对齐旧系统 isSuccess + errStr 列表展示语义。
 */
public record CarInfoImportResultDto(boolean success, List<String> messages) {
}
