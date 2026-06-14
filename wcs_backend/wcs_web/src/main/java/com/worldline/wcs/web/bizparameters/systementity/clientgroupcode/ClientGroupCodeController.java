package com.worldline.wcs.web.bizparameters.systementity.clientgroupcode;

import com.worldline.wcs.base.model.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/wcs/systementity/clientgroupcode")
public class ClientGroupCodeController {

    private static final String USER_ID_HEADER = "X-User-Id";

    private final ClientGroupCodeService clientGroupCodeService;

    public ClientGroupCodeController(ClientGroupCodeService clientGroupCodeService) {
        this.clientGroupCodeService = clientGroupCodeService;
    }

    @GetMapping("/query")
    public ApiResponse<ClientGroupCodeQueryResponse> query(
            @RequestParam(value = "page", required = false) Integer page,
            @RequestParam(value = "size", required = false) Integer size) {
        return ApiResponse.ok(clientGroupCodeService.query(page, size));
    }

    @GetMapping("/preadd")
    public ApiResponse<Void> preAdd() {
        return ApiResponse.ok();
    }

    @GetMapping("/detail")
    public ApiResponse<ClientGroupCodeDto> detail(@RequestParam("clientGroupId") String clientGroupId) {
        return ApiResponse.ok(clientGroupCodeService.detail(clientGroupId));
    }

    @GetMapping("/preupdate")
    public ApiResponse<ClientGroupCodePreUpdateResponse> preUpdate(@RequestParam("clientGroupId") String clientGroupId) {
        return ApiResponse.ok(clientGroupCodeService.preUpdate(clientGroupId));
    }

    @PostMapping("/add")
    public ApiResponse<Void> add(
            @RequestBody ClientGroupCodeSaveRequest request,
            @RequestHeader(value = USER_ID_HEADER, required = false) String userId) {
        clientGroupCodeService.create(request, userId);
        return ApiResponse.ok();
    }

    @PostMapping("/update")
    public ApiResponse<Void> update(
            @RequestBody ClientGroupCodeSaveRequest request,
            @RequestHeader(value = USER_ID_HEADER, required = false) String userId) {
        clientGroupCodeService.update(request, userId);
        return ApiResponse.ok();
    }

    @PostMapping("/remove")
    public ApiResponse<Void> remove(@RequestBody ClientGroupCodeRemoveRequest request) {
        clientGroupCodeService.remove(request);
        return ApiResponse.ok();
    }
}
