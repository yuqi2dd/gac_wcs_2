package com.worldline.wcs.web.system.terminaluser.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.system.terminaluser.dto.TerminalUserCheckAddResponse;
import com.worldline.wcs.web.system.terminaluser.dto.TerminalUserCreateRequest;
import com.worldline.wcs.web.system.terminaluser.dto.TerminalUserDeleteRequest;
import com.worldline.wcs.web.system.terminaluser.dto.TerminalUserDetailResponse;
import com.worldline.wcs.web.system.terminaluser.dto.TerminalUserPreAddResponse;
import com.worldline.wcs.web.system.terminaluser.dto.TerminalUserQueryFilter;
import com.worldline.wcs.web.system.terminaluser.dto.TerminalUserQueryResponse;
import com.worldline.wcs.web.system.terminaluser.dto.TerminalUserUpdateRequest;
import com.worldline.wcs.web.system.terminaluser.service.TerminalUserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/terminal-user")
public class TerminalUserController {

    private final TerminalUserService terminalUserService;

    public TerminalUserController(TerminalUserService terminalUserService) {
        this.terminalUserService = terminalUserService;
    }

    @GetMapping("/query")
    public ApiResponse<TerminalUserQueryResponse> query(
            @RequestParam(value = "page", required = false) Integer page,
            @RequestParam(value = "size", required = false) Integer size,
            @RequestParam(value = "userId", required = false) String userId,
            @RequestParam(value = "terminalId", required = false) String terminalId,
            @RequestParam(value = "positionId", required = false) String positionId,
            @RequestParam(value = "isValid", required = false) String isValid) {
        return ApiResponse.ok(terminalUserService.query(page, size, new TerminalUserQueryFilter(userId, terminalId, positionId, isValid)));
    }

    @GetMapping("/preadd")
    public ApiResponse<TerminalUserPreAddResponse> preAdd() {
        return ApiResponse.ok(terminalUserService.preAdd());
    }

    @GetMapping("/preupdate")
    public ApiResponse<TerminalUserDetailResponse> preUpdate(@RequestParam("id") String id) {
        return ApiResponse.ok(terminalUserService.preUpdate(id));
    }

    @PostMapping("/add")
    public ApiResponse<Void> add(@RequestBody TerminalUserCreateRequest req) {
        terminalUserService.create(req);
        return ApiResponse.ok();
    }

    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody TerminalUserUpdateRequest req) {
        terminalUserService.update(req);
        return ApiResponse.ok();
    }

    @PostMapping("/delete")
    public ApiResponse<Void> delete(@RequestBody TerminalUserDeleteRequest req) {
        terminalUserService.delete(req == null ? null : req.getId());
        return ApiResponse.ok();
    }

    @GetMapping("/checkadd")
    public ApiResponse<TerminalUserCheckAddResponse> checkAdd(
            @RequestParam("userId") String userId,
            @RequestParam("terminalId") String terminalId,
            @RequestParam(value = "excludeId", required = false) String excludeId) {
        return ApiResponse.ok(terminalUserService.checkAdd(userId, terminalId, excludeId));
    }
}
