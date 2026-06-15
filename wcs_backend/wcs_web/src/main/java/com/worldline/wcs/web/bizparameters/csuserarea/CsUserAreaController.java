package com.worldline.wcs.web.bizparameters.csuserarea;

import com.worldline.wcs.base.model.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/wcs/csuserarea")
public class CsUserAreaController {

    private final CsUserAreaService csUserAreaService;

    public CsUserAreaController(CsUserAreaService csUserAreaService) {
        this.csUserAreaService = csUserAreaService;
    }

    @GetMapping("/query")
    public ApiResponse<CsUserAreaQueryResponse> query(
            @RequestParam(value = "page", required = false) Integer page,
            @RequestParam(value = "size", required = false) Integer size,
            @RequestParam(value = "userId", required = false) String userId) {
        return ApiResponse.ok(csUserAreaService.query(page, size, userId));
    }

    @GetMapping("/preadd")
    public ApiResponse<CsUserAreaPreAddResponse> preAdd() {
        return ApiResponse.ok(csUserAreaService.preAdd());
    }

    @GetMapping("/users-by-position")
    public ApiResponse<CsUserAreaUsersByPositionResponse> usersByPosition(@RequestParam("positionId") String positionId) {
        return ApiResponse.ok(csUserAreaService.usersByPosition(positionId));
    }

    @GetMapping("/preupdate")
    public ApiResponse<CsUserAreaPreUpdateResponse> preUpdate(
            @RequestParam("userId") String userId,
            @RequestParam("areaCode") String areaCode,
            @RequestParam("taskCategory") String taskCategory,
            @RequestParam("positionId") String positionId,
            @RequestParam("type") String type,
            @RequestParam("outsourceLitigaFlag") String outsourceLitigaFlag) {
        return ApiResponse.ok(csUserAreaService.preUpdate(userId, areaCode, taskCategory, positionId, type, outsourceLitigaFlag));
    }

    @PostMapping("/add")
    public ApiResponse<Void> add(@RequestBody CsUserAreaSaveRequest request) {
        csUserAreaService.add(request);
        return ApiResponse.ok();
    }

    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody CsUserAreaUpdateRequest request) {
        csUserAreaService.update(request);
        return ApiResponse.ok();
    }

    @PostMapping("/remove")
    public ApiResponse<Void> remove(@RequestBody CsUserAreaRemoveRequest request) {
        csUserAreaService.remove(request);
        return ApiResponse.ok();
    }
}
