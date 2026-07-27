package com.worldline.wcs.web.rulemanager.maintain.controller;

import com.worldline.wcs.base.model.ApiResponse;
import com.worldline.wcs.web.rulemanager.common.dto.AttributeOptionDto;
import com.worldline.wcs.web.rulemanager.common.dto.DecisionTableDto;
import com.worldline.wcs.web.rulemanager.common.dto.EnumOptionDto;
import com.worldline.wcs.web.rulemanager.common.dto.OperatorOptionDto;
import com.worldline.wcs.web.rulemanager.common.dto.RuleScriptDto;
import com.worldline.wcs.web.rulemanager.common.dto.RuleSetDetailDto;
import com.worldline.wcs.web.rulemanager.common.dto.RuleSetHistoryItemDto;
import com.worldline.wcs.web.rulemanager.common.dto.RuleSetTypeListItemDto;
import com.worldline.wcs.web.rulemanager.maintain.dto.ConditionDefRequest;
import com.worldline.wcs.web.rulemanager.maintain.dto.DeployApplyRequest;
import com.worldline.wcs.web.rulemanager.maintain.dto.EditRowRequest;
import com.worldline.wcs.web.rulemanager.maintain.service.RuleMaintainService;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 规则维护 API。 */
@RestController
@RequestMapping("/rule-manager/rule-maintain")
public class RuleMaintainController {

    private final RuleMaintainService ruleMaintainService;

    public RuleMaintainController(RuleMaintainService ruleMaintainService) {
        this.ruleMaintainService = ruleMaintainService;
    }

    @GetMapping("/list")
    public ApiResponse<List<RuleSetTypeListItemDto>> list() {
        return ApiResponse.ok(ruleMaintainService.list());
    }

    @PostMapping("/open-edit")
    public ApiResponse<RuleSetDetailDto> openEdit(@RequestBody Map<String, String> body) {
        return ApiResponse.ok(ruleMaintainService.openEdit(body.get("ruleType")));
    }

    @PostMapping("/open-history-edit")
    public ApiResponse<RuleSetDetailDto> openHistoryEdit(@RequestBody Map<String, String> body) {
        return ApiResponse.ok(ruleMaintainService.openHistoryEdit(body.get("ruleType"), body.get("ruleKey")));
    }

    @PostMapping("/reset")
    public ApiResponse<Void> reset(@RequestBody Map<String, String> body) {
        ruleMaintainService.reset(body.get("ruleType"));
        return ApiResponse.ok();
    }

    @GetMapping("/detail")
    public ApiResponse<RuleSetDetailDto> detail(@RequestParam("ruleType") String ruleType) {
        return ApiResponse.ok(ruleMaintainService.detail(ruleType));
    }

    @GetMapping("/table")
    public ApiResponse<DecisionTableDto> table(
            @RequestParam("ruleType") String ruleType, @RequestParam("tableKey") String tableKey) {
        return ApiResponse.ok(ruleMaintainService.table(ruleType, tableKey));
    }

    @PostMapping("/create-table")
    public ApiResponse<RuleSetDetailDto> createTable(@RequestBody Map<String, String> body) {
        return ApiResponse.ok(ruleMaintainService.createTable(body.get("ruleType"), body.get("tableName")));
    }

    @PostMapping("/remove-table")
    public ApiResponse<RuleSetDetailDto> removeTable(@RequestBody Map<String, String> body) {
        return ApiResponse.ok(ruleMaintainService.removeTable(body.get("ruleType"), body.get("tableKey")));
    }

    @PostMapping("/modify-table-name")
    public ApiResponse<RuleSetDetailDto> modifyTableName(@RequestBody Map<String, String> body) {
        return ApiResponse.ok(
                ruleMaintainService.modifyTableName(body.get("ruleType"), body.get("tableKey"), body.get("tableName")));
    }

    @PostMapping("/add-condition-def")
    public ApiResponse<DecisionTableDto> addConditionDef(@RequestBody ConditionDefRequest request) {
        return ApiResponse.ok(ruleMaintainService.addConditionDef(request));
    }

    @PostMapping("/remove-condition-def")
    public ApiResponse<DecisionTableDto> removeConditionDef(@RequestBody ConditionDefRequest request) {
        return ApiResponse.ok(ruleMaintainService.removeConditionDef(request));
    }

    @PostMapping("/move-condition-def")
    public ApiResponse<DecisionTableDto> moveConditionDef(@RequestBody Map<String, Object> body) {
        return ApiResponse.ok(ruleMaintainService.moveConditionDef(
                (String) body.get("ruleType"),
                (String) body.get("tableKey"),
                (String) body.get("conditionDefKey"),
                Boolean.TRUE.equals(body.get("up"))));
    }

    @PostMapping("/add-row")
    public ApiResponse<DecisionTableDto> addRow(@RequestBody Map<String, String> body) {
        return ApiResponse.ok(ruleMaintainService.addRow(body.get("ruleType"), body.get("tableKey")));
    }

    @PostMapping("/edit-row")
    public ApiResponse<DecisionTableDto> editRow(@RequestBody EditRowRequest request) {
        return ApiResponse.ok(ruleMaintainService.editRow(request));
    }

    @PostMapping("/remove-row")
    public ApiResponse<DecisionTableDto> removeRow(@RequestBody Map<String, String> body) {
        return ApiResponse.ok(
                ruleMaintainService.removeRow(body.get("ruleType"), body.get("tableKey"), body.get("rowKey")));
    }

    @PostMapping("/recover-row")
    public ApiResponse<DecisionTableDto> recoverRow(@RequestBody Map<String, String> body) {
        return ApiResponse.ok(
                ruleMaintainService.recoverRow(body.get("ruleType"), body.get("tableKey"), body.get("rowKey")));
    }

    @PostMapping("/copy-row")
    public ApiResponse<DecisionTableDto> copyRow(@RequestBody Map<String, String> body) {
        return ApiResponse.ok(
                ruleMaintainService.copyRow(body.get("ruleType"), body.get("tableKey"), body.get("rowKey")));
    }

    @PostMapping("/move-row")
    public ApiResponse<DecisionTableDto> moveRow(@RequestBody Map<String, Object> body) {
        return ApiResponse.ok(ruleMaintainService.moveRow(
                (String) body.get("ruleType"),
                (String) body.get("tableKey"),
                (String) body.get("rowKey"),
                Boolean.TRUE.equals(body.get("up"))));
    }

    @PostMapping("/move-row-to")
    public ApiResponse<DecisionTableDto> moveRowTo(@RequestBody Map<String, Object> body) {
        return ApiResponse.ok(ruleMaintainService.moveRowTo(
                (String) body.get("ruleType"),
                (String) body.get("tableKey"),
                (String) body.get("rowKey"),
                ((Number) body.get("targetSeq")).intValue()));
    }

    @GetMapping("/history")
    public ApiResponse<List<RuleSetHistoryItemDto>> history(@RequestParam("ruleType") String ruleType) {
        return ApiResponse.ok(ruleMaintainService.history(ruleType));
    }

    @GetMapping("/script")
    public ApiResponse<RuleScriptDto> script(@RequestParam("ruleType") String ruleType) {
        return ApiResponse.ok(ruleMaintainService.script(ruleType));
    }

    @PostMapping("/deploy-apply")
    public ApiResponse<RuleSetDetailDto> deployApply(@RequestBody DeployApplyRequest request) {
        return ApiResponse.ok(ruleMaintainService.deployApply(request));
    }

    @PostMapping("/cancel-deploy-apply")
    public ApiResponse<RuleSetDetailDto> cancelDeployApply(@RequestBody Map<String, String> body) {
        return ApiResponse.ok(ruleMaintainService.cancelDeployApply(body.get("ruleType")));
    }

    @GetMapping("/attributes")
    public ApiResponse<List<AttributeOptionDto>> attributes(@RequestParam("ruleType") String ruleType) {
        return ApiResponse.ok(ruleMaintainService.listAttributes(ruleType));
    }

    @GetMapping("/operators")
    public ApiResponse<List<OperatorOptionDto>> operators(
            @RequestParam(value = "paramType", required = false) String paramType) {
        return ApiResponse.ok(ruleMaintainService.listOperators(paramType));
    }

    @GetMapping("/enum-options")
    public ApiResponse<List<EnumOptionDto>> enumOptions(@RequestParam("enumKey") String enumKey) {
        return ApiResponse.ok(ruleMaintainService.listEnumOptions(enumKey));
    }
}
