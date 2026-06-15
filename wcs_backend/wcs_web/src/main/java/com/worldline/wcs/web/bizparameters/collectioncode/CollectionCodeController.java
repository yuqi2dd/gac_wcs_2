package com.worldline.wcs.web.bizparameters.collectioncode;

import com.worldline.wcs.base.model.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/wcs/collectioncode")
public class CollectionCodeController {

    private static final String USER_ID_HEADER = "X-User-Id";

    private final CollectionCodeService collectionCodeService;

    public CollectionCodeController(CollectionCodeService collectionCodeService) {
        this.collectionCodeService = collectionCodeService;
    }

    @GetMapping("/query")
    public ApiResponse<CollectionCodeQueryResponse> query(
            @RequestParam(value = "page", required = false) Integer page,
            @RequestParam(value = "size", required = false) Integer size) {
        return ApiResponse.ok(collectionCodeService.query(page, size));
    }

    @GetMapping("/preadd")
    public ApiResponse<Void> preAdd() {
        return ApiResponse.ok();
    }

    @GetMapping("/detail")
    public ApiResponse<CollectionCodeDto> detail(@RequestParam("collectionCodeId") String collectionCodeId) {
        return ApiResponse.ok(collectionCodeService.detail(collectionCodeId));
    }

    @GetMapping("/preupdate")
    public ApiResponse<CollectionCodePreUpdateResponse> preUpdate(@RequestParam("collectionCodeId") String collectionCodeId) {
        return ApiResponse.ok(collectionCodeService.preUpdate(collectionCodeId));
    }

    @PostMapping("/add")
    public ApiResponse<Void> add(
            @RequestBody CollectionCodeSaveRequest request,
            @RequestHeader(value = USER_ID_HEADER, required = false) String userId) {
        collectionCodeService.create(request, userId);
        return ApiResponse.ok();
    }

    @PostMapping("/update")
    public ApiResponse<Void> update(
            @RequestBody CollectionCodeSaveRequest request,
            @RequestHeader(value = USER_ID_HEADER, required = false) String userId) {
        collectionCodeService.update(request, userId);
        return ApiResponse.ok();
    }

    @PostMapping("/remove")
    public ApiResponse<Void> remove(@RequestBody CollectionCodeRemoveRequest request) {
        collectionCodeService.remove(request);
        return ApiResponse.ok();
    }
}

