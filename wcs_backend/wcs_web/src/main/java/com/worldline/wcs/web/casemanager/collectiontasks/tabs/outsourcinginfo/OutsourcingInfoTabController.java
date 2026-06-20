package com.worldline.wcs.web.casemanager.collectiontasks.tabs.outsourcinginfo;

import com.worldline.wcs.base.model.ApiResponse;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/case-manager/collection-tasks/tabs/outsourcing-info")
public class OutsourcingInfoTabController {

    private final OutsourcingInfoTabService outsourcingInfoTabService;

    public OutsourcingInfoTabController(OutsourcingInfoTabService outsourcingInfoTabService) {
        this.outsourcingInfoTabService = outsourcingInfoTabService;
    }

    @GetMapping
    public ApiResponse<OutsourcingInfoTabDto> detail(
            @RequestHeader(value = "X-Position-Id", required = false) String headerPositionId,
            @RequestParam("caseId") String caseId,
            @RequestParam(value = "positionId", required = false) String positionId) {
        String resolvedPositionId = StringUtils.hasText(positionId) ? positionId.trim() : headerPositionId;
        return ApiResponse.ok(outsourcingInfoTabService.detail(caseId, resolvedPositionId));
    }
}
