package com.worldline.wcs.web.rulemanager.query.service;

import com.worldline.wcs.web.rulemanager.common.dto.DecisionTableDto;
import com.worldline.wcs.web.rulemanager.common.dto.RuleSetDetailDto;
import com.worldline.wcs.web.rulemanager.common.dto.RuleSetTypeListItemDto;
import com.worldline.wcs.web.rulemanager.common.domain.RuleSet;
import com.worldline.wcs.web.rulemanager.common.service.RuleSetAssemblyService;
import com.worldline.wcs.web.rulemanager.common.service.RuleSetExportService;
import java.util.List;
import org.springframework.stereotype.Service;

/** 规则查询业务：只读当前发布版。 */
@Service
public class RuleQueryService {

    private final RuleSetAssemblyService assemblyService;
    private final RuleSetExportService exportService;

    public RuleQueryService(RuleSetAssemblyService assemblyService, RuleSetExportService exportService) {
        this.assemblyService = assemblyService;
        this.exportService = exportService;
    }

    public List<RuleSetTypeListItemDto> list() {
        return assemblyService.listTypes();
    }

    public RuleSetDetailDto detail(String ruleType) {
        return assemblyService.toDetailDto(assemblyService.getCurrentRuleSetForView(ruleType));
    }

    public DecisionTableDto table(String ruleType, String tableKey) {
        return assemblyService.toDecisionTableDto(assemblyService.getCurrentRuleSetForView(ruleType), tableKey);
    }

    public byte[] export(String ruleType) {
        RuleSet ruleSet = assemblyService.getCurrentRuleSetForView(ruleType);
        return exportService.export(ruleSet);
    }

    public String exportFileName(String ruleType) {
        RuleSet ruleSet = assemblyService.getCurrentRuleSetForView(ruleType);
        String name = ruleSet.getRuleSetTypeInfo().getRuleSetName();
        String seq = ruleSet.getRuleSetInfo() != null ? ruleSet.getRuleSetInfo().getSeq() : "empty";
        return (name != null ? name : "ruleset") + "_" + seq + ".xls";
    }
}
