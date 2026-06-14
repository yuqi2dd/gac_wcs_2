package com.worldline.wcs.web.bizparameters.systementity.fraudflag;

import com.worldline.wcs.base.model.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/wcs/systementity/fraudflag")
public class FraudFlagController {

    private static final String USER_ID_HEADER = "X-User-Id";

    private final FraudFlagService fraudFlagService;

    public FraudFlagController(FraudFlagService fraudFlagService) {
        this.fraudFlagService = fraudFlagService;
    }

    @GetMapping("/query")
    public ApiResponse<FraudFlagQueryResponse> query(
            @RequestParam(value = "page", required = false) Integer page,
            @RequestParam(value = "size", required = false) Integer size) {
        return ApiResponse.ok(fraudFlagService.query(page, size));
    }

    @GetMapping("/preadd")
    public ApiResponse<Void> preAdd() {
        return ApiResponse.ok();
    }

    @GetMapping("/detail")
    public ApiResponse<FraudFlagDto> detail(@RequestParam("fraudId") String fraudId) {
        return ApiResponse.ok(fraudFlagService.detail(fraudId));
    }

    @GetMapping("/preupdate")
    public ApiResponse<FraudFlagPreUpdateResponse> preUpdate(@RequestParam("fraudId") String fraudId) {
        return ApiResponse.ok(fraudFlagService.preUpdate(fraudId));
    }

    @PostMapping("/add")
    public ApiResponse<Void> add(
            @RequestBody FraudFlagSaveRequest request,
            @RequestHeader(value = USER_ID_HEADER, required = false) String userId) {
        fraudFlagService.create(request, userId);
        return ApiResponse.ok();
    }

    @PostMapping("/update")
    public ApiResponse<Void> update(
            @RequestBody FraudFlagSaveRequest request,
            @RequestHeader(value = USER_ID_HEADER, required = false) String userId) {
        fraudFlagService.update(request, userId);
        return ApiResponse.ok();
    }

    @PostMapping("/remove")
    public ApiResponse<Void> remove(@RequestBody FraudFlagRemoveRequest request) {
        fraudFlagService.remove(request);
        return ApiResponse.ok();
    }
}
