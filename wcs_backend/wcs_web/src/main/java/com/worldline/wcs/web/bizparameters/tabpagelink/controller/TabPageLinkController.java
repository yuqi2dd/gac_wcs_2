package com.worldline.wcs.web.bizparameters.tabpagelink.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.bizparameters.tabpagelink.dto.TabPageLinkAddRequest;
import com.worldline.wcs.web.bizparameters.tabpagelink.dto.TabPageLinkCheckAddResponse;
import com.worldline.wcs.web.bizparameters.tabpagelink.dto.TabPageLinkDeleteRequest;
import com.worldline.wcs.web.bizparameters.tabpagelink.dto.TabPageLinkPreAddResponse;
import com.worldline.wcs.web.bizparameters.tabpagelink.dto.TabPageLinkQueryFilter;
import com.worldline.wcs.web.bizparameters.tabpagelink.dto.TabPageLinkQueryResponse;
import com.worldline.wcs.web.bizparameters.tabpagelink.dto.TabPageLinkUpdateRequest;
import com.worldline.wcs.web.bizparameters.tabpagelink.service.TabPageLinkService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/wcs/operatetab/tabpagelink")
public class TabPageLinkController {

    private final TabPageLinkService tabPageLinkService;

    public TabPageLinkController(TabPageLinkService tabPageLinkService) {
        this.tabPageLinkService = tabPageLinkService;
    }

    @GetMapping("/query")
    public ApiResponse<TabPageLinkQueryResponse> query(
            @RequestParam(value = "page", required = false) Integer page,
            @RequestParam(value = "size", required = false) Integer size,
            @RequestParam(value = "type", required = false) String type,
            @RequestParam(value = "caseTypeId", required = false) String caseTypeId,
            @RequestParam(value = "taskCategoryId", required = false) String taskCategoryId,
            @RequestParam(value = "tabPageCode", required = false) String tabPageCode,
            @RequestParam(value = "position", required = false) String position,
            @RequestParam(value = "isSme", required = false) String isSme) {
        return ApiResponse.ok(tabPageLinkService.query(
                page,
                size,
                new TabPageLinkQueryFilter(type, caseTypeId, taskCategoryId, tabPageCode, position, isSme)));
    }

    @GetMapping("/preadd")
    public ApiResponse<TabPageLinkPreAddResponse> preAdd() {
        return ApiResponse.ok(tabPageLinkService.preAdd());
    }

    @PostMapping("/add")
    public ApiResponse<Void> add(@RequestBody TabPageLinkAddRequest req) {
        tabPageLinkService.create(req);
        return ApiResponse.ok();
    }

    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody TabPageLinkUpdateRequest req) {
        tabPageLinkService.update(req);
        return ApiResponse.ok();
    }

    @PostMapping("/delete")
    public ApiResponse<Void> delete(@RequestBody TabPageLinkDeleteRequest req) {
        tabPageLinkService.delete(req == null ? null : req.getId());
        return ApiResponse.ok();
    }

    @GetMapping("/checkadd")
    public ApiResponse<TabPageLinkCheckAddResponse> checkAdd(
            @RequestParam("type") String type,
            @RequestParam(value = "caseTypeId", required = false) String caseTypeId,
            @RequestParam(value = "taskCategoryId", required = false) String taskCategoryId,
            @RequestParam("tabPageCode") String tabPageCode,
            @RequestParam(value = "position", required = false) String position,
            @RequestParam(value = "isSme", required = false) String isSme) {
        return ApiResponse.ok(tabPageLinkService.checkAdd(type, caseTypeId, taskCategoryId, tabPageCode, position, isSme));
    }
}
