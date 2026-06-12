package com.worldline.wcs.web.bizparameters.operationlink.dto;

import java.util.List;

public record OperationLinkPreAddResponse(
        List<OperationLinkSelectOption> operateList,
        List<OperationLinkSelectOption> caseTypeList,
        List<OperationLinkSelectOption> taskCategoryList,
        List<OperationLinkSelectOption> positionList) {
}
