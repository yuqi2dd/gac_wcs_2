package com.worldline.wcs.web.bizparameters.systementity.attachmenttype;

import com.worldline.wcs.base.model.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/wcs/systementity/attachmenttype")
public class AttachmentTypeController {

    private final AttachmentTypeService attachmentTypeService;

    public AttachmentTypeController(AttachmentTypeService attachmentTypeService) {
        this.attachmentTypeService = attachmentTypeService;
    }

    @GetMapping("/query")
    public ApiResponse<AttachmentTypeQueryResponse> query(
            @RequestParam(value = "page", required = false) Integer page,
            @RequestParam(value = "size", required = false) Integer size) {
        return ApiResponse.ok(attachmentTypeService.query(page, size));
    }

    @GetMapping("/preadd")
    public ApiResponse<Void> preAdd() {
        return ApiResponse.ok();
    }

    @GetMapping("/detail")
    public ApiResponse<AttachmentTypeDto> detail(@RequestParam("typId") String typId) {
        return ApiResponse.ok(attachmentTypeService.detail(typId));
    }

    @GetMapping("/preupdate")
    public ApiResponse<AttachmentTypePreUpdateResponse> preUpdate(@RequestParam("typId") String typId) {
        return ApiResponse.ok(attachmentTypeService.preUpdate(typId));
    }

    @PostMapping("/add")
    public ApiResponse<Void> add(@RequestBody AttachmentTypeSaveRequest request) {
        attachmentTypeService.create(request);
        return ApiResponse.ok();
    }

    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody AttachmentTypeSaveRequest request) {
        attachmentTypeService.update(request);
        return ApiResponse.ok();
    }

    @PostMapping("/remove")
    public ApiResponse<Void> remove(@RequestBody AttachmentTypeRemoveRequest request) {
        attachmentTypeService.remove(request);
        return ApiResponse.ok();
    }
}
