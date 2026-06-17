package com.worldline.wcs.web.casemanager.collectiontasks.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionTaskBatchDesensitizationRequest;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionTaskBatchDesensitizationResponse;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionTaskCategoryDto;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionTaskCloseRequest;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionTaskDetailDto;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionTaskNextTaskResponse;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionTaskQueryRequest;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionTaskQueryResponse;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionTaskTransferOptionsResponse;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionTaskTransferRequest;
import com.worldline.wcs.web.casemanager.collectiontasks.service.CollectionTaskService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/wcs/case-manager/collection-tasks")
public class CollectionTaskController {

    private final CollectionTaskService collectionTaskService;

    public CollectionTaskController(CollectionTaskService collectionTaskService) {
        this.collectionTaskService = collectionTaskService;
    }

    @GetMapping("/categories")
    public ApiResponse<List<CollectionTaskCategoryDto>> categories(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Position-Id", required = false) String positionId) {
        return ApiResponse.ok(collectionTaskService.categories(userId, positionId));
    }

    @PostMapping("/query")
    public ApiResponse<CollectionTaskQueryResponse> query(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Position-Id", required = false) String positionId,
            @RequestBody(required = false) CollectionTaskQueryRequest request) {
        return ApiResponse.ok(collectionTaskService.query(userId, positionId, request));
    }

    @GetMapping("/detail/{taskId}")
    public ApiResponse<CollectionTaskDetailDto> detail(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Position-Id", required = false) String positionId,
            @PathVariable("taskId") String taskId,
            @RequestParam(value = "taskCategoryId", required = false) String taskCategoryId,
            @RequestParam(value = "type", required = false) String type) {
        return ApiResponse.ok(collectionTaskService.detail(userId, positionId, taskId, taskCategoryId, type));
    }

    @GetMapping("/next-task")
    public ApiResponse<CollectionTaskNextTaskResponse> nextTask(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Position-Id", required = false) String positionId,
            @RequestParam("currentTaskId") String currentTaskId,
            @RequestParam(value = "taskCategoryId", required = false) String taskCategoryId,
            @RequestParam(value = "type", required = false) String type,
            @RequestParam(value = "bpName", required = false) String bpName,
            @RequestParam(value = "contractNo", required = false) String contractNo,
            @RequestParam(value = "createTime", required = false) String createTime,
            @RequestParam(value = "province", required = false) String province,
            @RequestParam(value = "city", required = false) String city,
            @RequestParam(value = "actionCode", required = false) String actionCode,
            @RequestParam(value = "overdueDD1", required = false) String overdueDD1,
            @RequestParam(value = "overdueDD2", required = false) String overdueDD2,
            @RequestParam(value = "outstandingAmt1", required = false) String outstandingAmt1,
            @RequestParam(value = "outstandingAmt2", required = false) String outstandingAmt2,
            @RequestParam(value = "scoreCard1", required = false) String scoreCard1,
            @RequestParam(value = "scoreCard2", required = false) String scoreCard2,
            @RequestParam(value = "m2RiskLevel", required = false) String m2RiskLevel,
            @RequestParam(value = "repossStatus", required = false) String repossStatus,
            @RequestParam(value = "jlFlag", required = false) String jlFlag,
            @RequestParam(value = "lawstep", required = false) String lawstep,
            @RequestParam(value = "firstOrderField", required = false) String firstOrderField,
            @RequestParam(value = "firstSort", required = false) String firstSort,
            @RequestParam(value = "secondOrderField", required = false) String secondOrderField,
            @RequestParam(value = "secondSort", required = false) String secondSort) {
        CollectionTaskQueryRequest request = new CollectionTaskQueryRequest();
        request.setTaskCategoryId(taskCategoryId);
        request.setType(type);
        request.setBpName(bpName);
        request.setContractNo(contractNo);
        request.setCreateTime(createTime);
        request.setProvince(province);
        request.setCity(city);
        request.setActionCode(actionCode);
        request.setOverdueDD1(overdueDD1);
        request.setOverdueDD2(overdueDD2);
        request.setOutstandingAmt1(outstandingAmt1);
        request.setOutstandingAmt2(outstandingAmt2);
        request.setScoreCard1(scoreCard1);
        request.setScoreCard2(scoreCard2);
        request.setM2RiskLevel(m2RiskLevel);
        request.setRepossStatus(repossStatus);
        request.setJlFlag(jlFlag);
        request.setLawstep(lawstep);
        request.setFirstOrderField(firstOrderField);
        request.setFirstSort(firstSort);
        request.setSecondOrderField(secondOrderField);
        request.setSecondSort(secondSort);
        return ApiResponse.ok(collectionTaskService.nextTask(userId, positionId, currentTaskId, request));
    }

    @GetMapping("/transfer-options")
    public ApiResponse<CollectionTaskTransferOptionsResponse> transferOptions(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Position-Id", required = false) String positionId,
            @RequestParam("taskId") String taskId,
            @RequestParam(value = "targetTaskCategoryId", required = false) String targetTaskCategoryId,
            @RequestParam(value = "targetPositionId", required = false) String targetPositionId) {
        return ApiResponse.ok(collectionTaskService.transferOptions(userId, positionId, taskId, targetTaskCategoryId, targetPositionId));
    }

    @PostMapping("/transfer")
    public ApiResponse<Void> transfer(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Position-Id", required = false) String positionId,
            @RequestBody CollectionTaskTransferRequest request) {
        collectionTaskService.transfer(userId, positionId, request);
        return ApiResponse.ok();
    }

    @PostMapping("/close-manual")
    public ApiResponse<Void> closeManual(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Position-Id", required = false) String positionId,
            @RequestBody CollectionTaskCloseRequest request) {
        collectionTaskService.closeManual(userId, positionId, request);
        return ApiResponse.ok();
    }

    @PostMapping("/close-closing")
    public ApiResponse<Void> closeClosing(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Position-Id", required = false) String positionId,
            @RequestBody CollectionTaskCloseRequest request) {
        collectionTaskService.closeClosing(userId, positionId, request);
        return ApiResponse.ok();
    }

    @PostMapping("/batch-desensitization")
    public ApiResponse<CollectionTaskBatchDesensitizationResponse> batchDesensitization(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Position-Id", required = false) String positionId,
            @RequestBody CollectionTaskBatchDesensitizationRequest request) {
        return ApiResponse.ok(collectionTaskService.batchDesensitization(userId, positionId, request));
    }
}
