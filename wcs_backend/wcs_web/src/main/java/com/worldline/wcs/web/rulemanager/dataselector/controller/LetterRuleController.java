package com.worldline.wcs.web.rulemanager.dataselector.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.rulemanager.dataselector.DataSelectorConditionDefs;
import com.worldline.wcs.web.rulemanager.dataselector.dto.ConditionDefDto;
import com.worldline.wcs.web.rulemanager.dataselector.dto.DataSelectorListResponse;
import com.worldline.wcs.web.rulemanager.dataselector.dto.DataSelectorRowDetailDto;
import com.worldline.wcs.web.rulemanager.dataselector.dto.DataSelectorSaveRequest;
import com.worldline.wcs.web.rulemanager.dataselector.dto.ResultOptionDto;
import com.worldline.wcs.web.rulemanager.dataselector.service.DataSelectorConditionService;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 信函规则 API：固定映射表 TAB_002（tableType=1002）。 */
@RestController
@RequestMapping("/rule-manager/letter-rule")
public class LetterRuleController {

    private static final String TABLE_ID = DataSelectorConditionDefs.TABLE_LETTER;

    private final DataSelectorConditionService service;

    public LetterRuleController(DataSelectorConditionService service) {
        this.service = service;
    }

    @GetMapping("/condition-defs")
    public ApiResponse<List<ConditionDefDto>> conditionDefs() {
        return ApiResponse.ok(service.conditionDefs());
    }

    @GetMapping("/result-options")
    public ApiResponse<List<ResultOptionDto>> resultOptions() {
        return ApiResponse.ok(service.resultOptions(TABLE_ID));
    }

    @GetMapping("/list")
    public ApiResponse<DataSelectorListResponse> list() {
        return ApiResponse.ok(service.list(TABLE_ID));
    }

    @GetMapping("/detail/{rowId}")
    public ApiResponse<DataSelectorRowDetailDto> detail(@PathVariable("rowId") String rowId) {
        return ApiResponse.ok(service.detail(TABLE_ID, rowId));
    }

    @PostMapping("/create")
    public ApiResponse<Void> create(@RequestBody DataSelectorSaveRequest request) {
        service.create(TABLE_ID, request);
        return ApiResponse.ok();
    }

    @PutMapping("/update/{rowId}")
    public ApiResponse<Void> update(
            @PathVariable("rowId") String rowId, @RequestBody DataSelectorSaveRequest request) {
        service.update(TABLE_ID, rowId, request);
        return ApiResponse.ok();
    }

    @DeleteMapping("/delete/{rowId}")
    public ApiResponse<Void> delete(@PathVariable("rowId") String rowId) {
        service.delete(TABLE_ID, rowId);
        return ApiResponse.ok();
    }
}
