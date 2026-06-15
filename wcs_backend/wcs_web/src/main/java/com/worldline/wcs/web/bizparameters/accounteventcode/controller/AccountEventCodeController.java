package com.worldline.wcs.web.bizparameters.accounteventcode.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.bizparameters.accounteventcode.dto.AccountEventCodeDto;
import com.worldline.wcs.web.bizparameters.accounteventcode.dto.AccountEventCodePreUpdateResponse;
import com.worldline.wcs.web.bizparameters.accounteventcode.dto.AccountEventCodeQueryFilter;
import com.worldline.wcs.web.bizparameters.accounteventcode.dto.AccountEventCodeQueryResponse;
import com.worldline.wcs.web.bizparameters.accounteventcode.dto.AccountEventCodeSaveRequest;
import com.worldline.wcs.web.bizparameters.accounteventcode.service.AccountEventCodeService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/wcs/account/event/code")
public class AccountEventCodeController {

    private final AccountEventCodeService accountEventCodeService;

    public AccountEventCodeController(AccountEventCodeService accountEventCodeService) {
        this.accountEventCodeService = accountEventCodeService;
    }

    @GetMapping("/query")
    public ApiResponse<AccountEventCodeQueryResponse> query(
            @RequestParam(value = "page", required = false) Integer page,
            @RequestParam(value = "size", required = false) Integer size,
            @RequestParam(value = "eventKey", required = false) String eventKey,
            @RequestParam(value = "mainEventType", required = false) String mainEventType,
            @RequestParam(value = "mainEventDec", required = false) String mainEventDec,
            @RequestParam(value = "subEventType", required = false) String subEventType,
            @RequestParam(value = "subEventDec", required = false) String subEventDec,
            @RequestParam(value = "amountCode", required = false) String amountCode,
            @RequestParam(value = "amountDec", required = false) String amountDec,
            @RequestParam(value = "updateUserId", required = false) String updateUserId,
            @RequestParam(value = "updateDt", required = false) String updateDt) {
        AccountEventCodeQueryFilter filter = new AccountEventCodeQueryFilter(
                eventKey,
                mainEventType,
                mainEventDec,
                subEventType,
                subEventDec,
                amountCode,
                amountDec,
                updateUserId,
                updateDt);
        return ApiResponse.ok(accountEventCodeService.query(page, size, filter));
    }

    @GetMapping("/preadd")
    public ApiResponse<Void> preAdd() {
        return ApiResponse.ok(accountEventCodeService.preAdd());
    }

    @PostMapping("/add")
    public ApiResponse<Void> add(@RequestBody AccountEventCodeSaveRequest request) {
        accountEventCodeService.create(request);
        return ApiResponse.ok();
    }

    @GetMapping("/preupdate")
    public ApiResponse<AccountEventCodePreUpdateResponse> preUpdate(@RequestParam("eventKey") String eventKey) {
        return ApiResponse.ok(accountEventCodeService.preUpdate(eventKey));
    }

    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody AccountEventCodeSaveRequest request) {
        accountEventCodeService.update(request);
        return ApiResponse.ok();
    }

    @GetMapping("/viewdetail")
    public ApiResponse<AccountEventCodeDto> viewDetail(@RequestParam("eventKey") String eventKey) {
        return ApiResponse.ok(accountEventCodeService.detail(eventKey));
    }

    @DeleteMapping("/remove/{eventKey}")
    public ApiResponse<Void> remove(@PathVariable("eventKey") String eventKey) {
        accountEventCodeService.delete(eventKey);
        return ApiResponse.ok();
    }
}
