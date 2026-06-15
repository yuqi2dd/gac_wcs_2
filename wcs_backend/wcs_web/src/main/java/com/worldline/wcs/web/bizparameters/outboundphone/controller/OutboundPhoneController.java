package com.worldline.wcs.web.bizparameters.outboundphone.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.bizparameters.outboundphone.dto.OutboundPhoneCategoryMappingAddRequest;
import com.worldline.wcs.web.bizparameters.outboundphone.dto.OutboundPhoneCategoryMappingPreAddResponse;
import com.worldline.wcs.web.bizparameters.outboundphone.dto.OutboundPhoneCategoryMappingRow;
import com.worldline.wcs.web.bizparameters.outboundphone.dto.OutboundPhoneCheckResponse;
import com.worldline.wcs.web.bizparameters.outboundphone.dto.OutboundPhoneDetail;
import com.worldline.wcs.web.bizparameters.outboundphone.dto.OutboundPhonePreAddResponse;
import com.worldline.wcs.web.bizparameters.outboundphone.dto.OutboundPhonePreUpdateResponse;
import com.worldline.wcs.web.bizparameters.outboundphone.dto.OutboundPhoneQueryFilter;
import com.worldline.wcs.web.bizparameters.outboundphone.dto.OutboundPhoneQueryResponse;
import com.worldline.wcs.web.bizparameters.outboundphone.dto.OutboundPhoneSaveRequest;
import com.worldline.wcs.web.bizparameters.outboundphone.service.OutboundPhoneService;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/wcs/bizparameters/outbound-phone")
public class OutboundPhoneController {

    private final OutboundPhoneService outboundPhoneService;

    public OutboundPhoneController(OutboundPhoneService outboundPhoneService) {
        this.outboundPhoneService = outboundPhoneService;
    }

    @GetMapping("/query")
    public ApiResponse<OutboundPhoneQueryResponse> query(
            @RequestParam(value = "page", required = false) Integer page,
            @RequestParam(value = "size", required = false) Integer size,
            @RequestParam(value = "phoneNo", required = false) String phoneNo,
            @RequestParam(value = "isValid", required = false) String isValid,
            @RequestParam(value = "updateUserId", required = false) String updateUserId,
            @RequestParam(value = "updateDt", required = false) String updateDt) {
        return ApiResponse.ok(outboundPhoneService.query(page, size, new OutboundPhoneQueryFilter(phoneNo, isValid, updateUserId, updateDt)));
    }

    @GetMapping("/preadd")
    public ApiResponse<OutboundPhonePreAddResponse> preAdd() {
        return ApiResponse.ok(outboundPhoneService.preAdd());
    }

    @PostMapping("/add")
    public ApiResponse<Void> add(@RequestBody OutboundPhoneSaveRequest request) {
        outboundPhoneService.create(request);
        return ApiResponse.ok();
    }

    @GetMapping("/preupdate")
    public ApiResponse<OutboundPhonePreUpdateResponse> preUpdate(@RequestParam("sapId") String sapId) {
        return ApiResponse.ok(outboundPhoneService.preUpdate(sapId));
    }

    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody OutboundPhoneSaveRequest request) {
        outboundPhoneService.update(request);
        return ApiResponse.ok();
    }

    @GetMapping("/viewdetail")
    public ApiResponse<OutboundPhoneDetail> viewDetail(@RequestParam("sapId") String sapId) {
        return ApiResponse.ok(outboundPhoneService.detail(sapId));
    }

    @DeleteMapping("/remove/{sapId}")
    public ApiResponse<Void> remove(@PathVariable("sapId") String sapId) {
        outboundPhoneService.delete(sapId);
        return ApiResponse.ok();
    }

    @GetMapping("/check-phone-no")
    public ApiResponse<OutboundPhoneCheckResponse> checkPhoneNo(
            @RequestParam("phoneNo") String phoneNo,
            @RequestParam(value = "excludeSapId", required = false) String excludeSapId) {
        return ApiResponse.ok(outboundPhoneService.checkPhoneNo(phoneNo, excludeSapId));
    }

    @GetMapping("/category-mapping/query")
    public ApiResponse<List<OutboundPhoneCategoryMappingRow>> queryMappings() {
        return ApiResponse.ok(outboundPhoneService.queryMappings());
    }

    @GetMapping("/category-mapping/preadd")
    public ApiResponse<OutboundPhoneCategoryMappingPreAddResponse> mappingPreAdd() {
        return ApiResponse.ok(outboundPhoneService.mappingPreAdd());
    }

    @PostMapping("/category-mapping/add")
    public ApiResponse<Void> addMapping(@RequestBody OutboundPhoneCategoryMappingAddRequest request) {
        outboundPhoneService.addMapping(request);
        return ApiResponse.ok();
    }

    @DeleteMapping("/category-mapping/remove/{id}")
    public ApiResponse<Void> removeMapping(@PathVariable("id") String id) {
        outboundPhoneService.deleteMapping(id);
        return ApiResponse.ok();
    }
}
