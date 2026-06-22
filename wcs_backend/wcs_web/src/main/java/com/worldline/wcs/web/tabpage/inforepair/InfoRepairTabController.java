package com.worldline.wcs.web.tabpage.inforepair;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.tabpage.inforepair.InfoRepairTabDto.AdminAreaRowDto;
import com.worldline.wcs.web.tabpage.inforepair.InfoRepairTabDto.FeedbackDetailDto;
import com.worldline.wcs.web.tabpage.inforepair.InfoRepairTabDto.RegionOptionDto;
import com.worldline.wcs.web.tabpage.inforepair.InfoRepairTabRequests.AddressSaveRequest;
import com.worldline.wcs.web.tabpage.inforepair.InfoRepairTabRequests.CarRemarkRequest;
import com.worldline.wcs.web.tabpage.inforepair.InfoRepairTabRequests.FeedbackSaveRequest;
import com.worldline.wcs.web.tabpage.inforepair.InfoRepairTabRequests.OutsocSaveRequest;
import com.worldline.wcs.web.tabpage.inforepair.InfoRepairTabRequests.PhoneSaveRequest;
import com.worldline.wcs.web.tabpage.inforepair.InfoRepairTabRequests.StatusSaveRequest;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 信息修复页签 REST 接口。
 */
@RestController
@RequestMapping("/case-manager/tabs/info-repair")
public class InfoRepairTabController {

    private final InfoRepairTabService infoRepairTabService;

    public InfoRepairTabController(InfoRepairTabService infoRepairTabService) {
        this.infoRepairTabService = infoRepairTabService;
    }

    @GetMapping("/detail")
    public ApiResponse<InfoRepairTabDto> detail(
            @RequestParam("caseId") String caseId,
            @RequestParam(value = "contractNo", required = false) String contractNo) {
        return ApiResponse.ok(infoRepairTabService.detail(caseId, contractNo));
    }

    @PutMapping("/car-remark")
    public ApiResponse<InfoRepairTabDto> saveCarRemark(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestBody CarRemarkRequest request) {
        return ApiResponse.ok(infoRepairTabService.saveCarRemark(userId, request));
    }

    @PostMapping("/phones")
    public ApiResponse<InfoRepairTabDto> createPhone(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestBody PhoneSaveRequest request) {
        return ApiResponse.ok(infoRepairTabService.createPhone(userId, request));
    }

    @PutMapping("/phones/{id}")
    public ApiResponse<InfoRepairTabDto> updatePhone(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @PathVariable("id") String id,
            @RequestBody PhoneSaveRequest request) {
        return ApiResponse.ok(infoRepairTabService.updatePhone(userId, id, request));
    }

    @PostMapping("/addresses")
    public ApiResponse<InfoRepairTabDto> createAddress(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestBody AddressSaveRequest request) {
        return ApiResponse.ok(infoRepairTabService.createAddress(userId, request));
    }

    @PutMapping("/addresses/{id}")
    public ApiResponse<InfoRepairTabDto> updateAddress(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @PathVariable("id") String id,
            @RequestBody AddressSaveRequest request) {
        return ApiResponse.ok(infoRepairTabService.updateAddress(userId, id, request));
    }

    @PostMapping("/outsocs")
    public ApiResponse<InfoRepairTabDto> createOutsoc(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestBody OutsocSaveRequest request) {
        return ApiResponse.ok(infoRepairTabService.createOutsoc(userId, request));
    }

    @PutMapping("/outsocs/{id}")
    public ApiResponse<InfoRepairTabDto> updateOutsoc(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @PathVariable("id") String id,
            @RequestBody OutsocSaveRequest request) {
        return ApiResponse.ok(infoRepairTabService.updateOutsoc(userId, id, request));
    }

    @GetMapping("/feedback")
    public ApiResponse<FeedbackDetailDto> feedbackDetail(
            @RequestParam("caseId") String caseId,
            @RequestParam("feedbackId") String feedbackId,
            @RequestParam("feedbackType") String feedbackType) {
        return ApiResponse.ok(infoRepairTabService.feedbackDetail(caseId, feedbackId, feedbackType));
    }

    @PostMapping("/feedback")
    public ApiResponse<FeedbackDetailDto> saveFeedback(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestBody FeedbackSaveRequest request) {
        return ApiResponse.ok(infoRepairTabService.saveFeedback(userId, request));
    }

    @PutMapping("/status")
    public ApiResponse<InfoRepairTabDto> saveStatus(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestBody StatusSaveRequest request) {
        return ApiResponse.ok(infoRepairTabService.saveStatus(userId, request));
    }

    @GetMapping("/regions/provinces")
    public ApiResponse<List<RegionOptionDto>> listProvinces() {
        return ApiResponse.ok(infoRepairTabService.listProvinces());
    }

    @GetMapping("/regions/cities")
    public ApiResponse<List<RegionOptionDto>> listCities(@RequestParam("stateCde") String stateCde) {
        return ApiResponse.ok(infoRepairTabService.listCities(stateCde));
    }

    @GetMapping("/regions/towns")
    public ApiResponse<List<RegionOptionDto>> listTowns(
            @RequestParam("stateCde") String stateCde,
            @RequestParam("cityCode") String cityCode) {
        return ApiResponse.ok(infoRepairTabService.listTowns(stateCde, cityCode));
    }

    @GetMapping("/admin-area/search")
    public ApiResponse<List<AdminAreaRowDto>> searchAdminArea(
            @RequestParam("stateCde") String stateCde,
            @RequestParam("cityCode") String cityCode,
            @RequestParam(value = "townName", required = false) String townName,
            @RequestParam(value = "villageStreet", required = false) String villageStreet) {
        return ApiResponse.ok(infoRepairTabService.searchAdminArea(stateCde, cityCode, townName, villageStreet));
    }
}
