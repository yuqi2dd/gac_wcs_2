package com.worldline.wcs.web.casemanager.collectiontasks.tabs.reposshandleinfo;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.casemanager.collectiontasks.tabs.reposshandleinfo.RepossHandleInfoRequests.SaveBuyerPriceRequest;
import com.worldline.wcs.web.casemanager.collectiontasks.tabs.reposshandleinfo.RepossHandleInfoRequests.SaveEstimateRequest;
import com.worldline.wcs.web.casemanager.collectiontasks.tabs.reposshandleinfo.RepossHandleInfoRequests.SaveMemoRequest;
import com.worldline.wcs.web.casemanager.collectiontasks.tabs.reposshandleinfo.RepossHandleInfoRequests.SaveRepossEntryRequest;
import com.worldline.wcs.web.casemanager.collectiontasks.tabs.reposshandleinfo.RepossHandleInfoRequests.SaveRepossProcessRequest;
import com.worldline.wcs.web.casemanager.collectiontasks.tabs.reposshandleinfo.RepossHandleInfoRequests.SaveRepossPutRequest;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/case-manager/collection-tasks/tabs/reposs-handle-info")
public class RepossHandleInfoTabController {

    private final RepossHandleInfoTabService repossHandleInfoTabService;

    public RepossHandleInfoTabController(RepossHandleInfoTabService repossHandleInfoTabService) {
        this.repossHandleInfoTabService = repossHandleInfoTabService;
    }

    @GetMapping
    public ApiResponse<RepossHandleInfoTabDto> detail(
            @RequestHeader(value = "X-Position-Id", required = false) String headerPositionId,
            @RequestParam("caseId") String caseId,
            @RequestParam(value = "positionId", required = false) String positionId) {
        String resolvedPositionId = StringUtils.hasText(positionId) ? positionId.trim() : headerPositionId;
        return ApiResponse.ok(repossHandleInfoTabService.detail(caseId, resolvedPositionId));
    }

    @PutMapping("/reposs-entry")
    public ApiResponse<RepossHandleInfoTabDto.RepossEntryForm> saveRepossEntry(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestBody SaveRepossEntryRequest request) {
        return ApiResponse.ok(repossHandleInfoTabService.saveRepossEntry(userId, request));
    }

    @PutMapping("/reposs-process")
    public ApiResponse<RepossHandleInfoTabDto.RepossProcessForm> saveRepossProcess(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestBody SaveRepossProcessRequest request) {
        return ApiResponse.ok(repossHandleInfoTabService.saveRepossProcess(userId, request));
    }

    @PutMapping("/reposs-put")
    public ApiResponse<RepossHandleInfoTabDto.RepossPutForm> saveRepossPut(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestBody SaveRepossPutRequest request) {
        return ApiResponse.ok(repossHandleInfoTabService.saveRepossPut(userId, request));
    }

    @PostMapping("/estimates")
    public ApiResponse<RepossHandleInfoTabDto.EstimateRow> createEstimate(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestBody SaveEstimateRequest request) {
        return ApiResponse.ok(repossHandleInfoTabService.createEstimate(userId, request));
    }

    @PutMapping("/estimates/{estimateId}")
    public ApiResponse<RepossHandleInfoTabDto.EstimateRow> updateEstimate(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @PathVariable("estimateId") String estimateId,
            @RequestBody SaveEstimateRequest request) {
        return ApiResponse.ok(repossHandleInfoTabService.updateEstimate(userId, estimateId, request));
    }

    @DeleteMapping("/estimates/{estimateId}")
    public ApiResponse<Void> deleteEstimate(
            @RequestHeader(value = "X-Position-Id", required = false) String positionId,
            @PathVariable("estimateId") String estimateId) {
        repossHandleInfoTabService.deleteEstimate(positionId, estimateId);
        return ApiResponse.ok(null);
    }

    @PostMapping("/buyer-prices")
    public ApiResponse<RepossHandleInfoTabDto.BuyerPriceRow> createBuyerPrice(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestBody SaveBuyerPriceRequest request) {
        return ApiResponse.ok(repossHandleInfoTabService.createBuyerPrice(userId, request));
    }

    @PutMapping("/buyer-prices/{buyerPriceId}")
    public ApiResponse<RepossHandleInfoTabDto.BuyerPriceRow> updateBuyerPrice(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @PathVariable("buyerPriceId") String buyerPriceId,
            @RequestBody SaveBuyerPriceRequest request) {
        return ApiResponse.ok(repossHandleInfoTabService.updateBuyerPrice(userId, buyerPriceId, request));
    }

    @DeleteMapping("/buyer-prices/{buyerPriceId}")
    public ApiResponse<Void> deleteBuyerPrice(
            @RequestHeader(value = "X-Position-Id", required = false) String positionId,
            @PathVariable("buyerPriceId") String buyerPriceId) {
        repossHandleInfoTabService.deleteBuyerPrice(positionId, buyerPriceId);
        return ApiResponse.ok(null);
    }

    @PostMapping("/memos")
    public ApiResponse<RepossHandleInfoTabDto.MemoRow> createMemo(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestBody SaveMemoRequest request) {
        return ApiResponse.ok(repossHandleInfoTabService.createMemo(userId, request));
    }

    @PostMapping(value = "/attachments", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<RepossHandleInfoTabDto.AttachmentRow> uploadAttachment(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Position-Id", required = false) String positionId,
            @RequestParam("caseId") String caseId,
            @RequestParam("atmtType") String atmtType,
            @RequestParam(value = "realName", required = false) String realName,
            @RequestParam("file") MultipartFile file) {
        return ApiResponse.ok(repossHandleInfoTabService.uploadAttachment(
                userId, positionId, caseId, atmtType, realName, file));
    }

    @GetMapping("/attachments/{attachmentId}/download")
    public ResponseEntity<Resource> downloadAttachment(
            @PathVariable("attachmentId") String attachmentId) {
        return repossHandleInfoTabService.downloadAttachment(attachmentId);
    }

    @DeleteMapping("/attachments/{attachmentId}")
    public ApiResponse<Void> deleteAttachment(
            @RequestHeader(value = "X-Position-Id", required = false) String positionId,
            @PathVariable("attachmentId") String attachmentId) {
        repossHandleInfoTabService.deleteAttachment(positionId, attachmentId);
        return ApiResponse.ok(null);
    }
}
