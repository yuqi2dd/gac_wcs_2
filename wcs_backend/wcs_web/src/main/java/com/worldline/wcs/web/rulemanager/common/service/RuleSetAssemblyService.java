package com.worldline.wcs.web.rulemanager.common.service;

import com.worldline.wcs.base.enums.EnumLoader;
import com.worldline.wcs.base.jpa.legacyframe.RuleSetInfo;
import com.worldline.wcs.base.jpa.legacyframe.RuleSetInfoRepository;
import com.worldline.wcs.base.jpa.legacyframe.RuleSetTypeInfo;
import com.worldline.wcs.base.jpa.legacyframe.RuleSetTypeInfoRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.rulemanager.common.ReuiConstants;
import com.worldline.wcs.web.rulemanager.common.domain.ConditionCell;
import com.worldline.wcs.web.rulemanager.common.domain.ConditionDef;
import com.worldline.wcs.web.rulemanager.common.domain.ResultCell;
import com.worldline.wcs.web.rulemanager.common.domain.ResultDef;
import com.worldline.wcs.web.rulemanager.common.domain.RuleAttribute;
import com.worldline.wcs.web.rulemanager.common.domain.RuleEntity;
import com.worldline.wcs.web.rulemanager.common.domain.RuleRow;
import com.worldline.wcs.web.rulemanager.common.domain.RuleSet;
import com.worldline.wcs.web.rulemanager.common.domain.RuleSetContent;
import com.worldline.wcs.web.rulemanager.common.domain.RuleSetDef;
import com.worldline.wcs.web.rulemanager.common.domain.RuleTable;
import com.worldline.wcs.web.rulemanager.common.operator.OperatorRegistry;
import com.worldline.wcs.web.rulemanager.common.dto.AttributeOptionDto;
import com.worldline.wcs.web.rulemanager.common.dto.ConditionColumnDto;
import com.worldline.wcs.web.rulemanager.common.dto.DecisionTableDto;
import com.worldline.wcs.web.rulemanager.common.dto.DecisionTableRowDto;
import com.worldline.wcs.web.rulemanager.common.dto.ResultColumnDto;
import com.worldline.wcs.web.rulemanager.common.dto.ResultDefInfoDto;
import com.worldline.wcs.web.rulemanager.common.dto.RuleSetDetailDto;
import com.worldline.wcs.web.rulemanager.common.dto.RuleSetTableItemDto;
import com.worldline.wcs.web.rulemanager.common.dto.RuleSetTypeListItemDto;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

/**
 * 规则集组装与只读视图构建：Def + Content → RuleSet / DTO。
 */
@Service
public class RuleSetAssemblyService {

    private final RuleSetTypeInfoRepository ruleSetTypeInfoRepository;
    private final RuleSetInfoRepository ruleSetInfoRepository;
    private final RuleSetDefService ruleSetDefService;
    private final RuleSetContentService ruleSetContentService;
    private final EnumLoader enumLoader;

    public RuleSetAssemblyService(
            RuleSetTypeInfoRepository ruleSetTypeInfoRepository,
            RuleSetInfoRepository ruleSetInfoRepository,
            RuleSetDefService ruleSetDefService,
            RuleSetContentService ruleSetContentService,
            EnumLoader enumLoader) {
        this.ruleSetTypeInfoRepository = ruleSetTypeInfoRepository;
        this.ruleSetInfoRepository = ruleSetInfoRepository;
        this.ruleSetDefService = ruleSetDefService;
        this.ruleSetContentService = ruleSetContentService;
        this.enumLoader = enumLoader;
    }

    /** 列出全部规则集类型。 */
    public List<RuleSetTypeListItemDto> listTypes() {
        List<RuleSetTypeListItemDto> list = new ArrayList<>();
        for (RuleSetTypeInfo type : ruleSetTypeInfoRepository.findAll()) {
            RuleSetTypeListItemDto item = new RuleSetTypeListItemDto();
            item.setSeq(type.getSeq());
            item.setRuleSetName(type.getRuleSetName());
            item.setVersion(type.getCurRuleSetSeq());
            item.setDescription(type.getDescription());
            item.setDescriptionEn(type.getDescriptionEn());
            list.add(item);
        }
        list.sort(Comparator.comparing(RuleSetTypeListItemDto::getRuleSetName, Comparator.nullsLast(String::compareTo)));
        return list;
    }

    /** 装载当前发布版规则集（只读查询）。 */
    public RuleSet getCurrentRuleSetForView(String ruleType) {
        RuleSetTypeInfo type = requireType(ruleType);
        if (type.getCurRuleSetSeq() == null || type.getCurRuleSetSeq().isBlank()) {
            return assemble(type, null, null);
        }
        RuleSetInfo info = ruleSetInfoRepository
                .findById(type.getCurRuleSetSeq())
                .orElseThrow(() -> new WcsException(
                        "RULESET_CUR_MISSING", "当前发布版本不存在：" + type.getCurRuleSetSeq()));
        return assemble(type, info, null);
    }

    /** 按指定版本装载规则集。 */
    public RuleSet getRuleSetByVersion(String ruleType, String ruleKey, String modifyUser) {
        RuleSetTypeInfo type = requireType(ruleType);
        RuleSetInfo info = ruleSetInfoRepository
                .findById(ruleKey)
                .orElseThrow(() -> new WcsException("RULESET_NOT_FOUND", "规则集版本不存在：" + ruleKey));
        return assemble(type, info, modifyUser);
    }

    /** Def + DB Content 组装运行时 RuleSet。 */
    public RuleSet assemble(RuleSetTypeInfo type, RuleSetInfo info, String modifyUser) {
        RuleSetDef def = ruleSetDefService.getRuleSetDef(type.getSeq());
        RuleSet ruleSet = new RuleSet();
        ruleSet.setDef(def);
        ruleSet.setRuleSetTypeInfo(type);
        ruleSet.setStatus(ReuiConstants.RULE_STATUS_UNMODIFIED);

        Map<String, RuleEntity> entityMap = new LinkedHashMap<>();
        Map<String, RuleAttribute> attributeMap = new LinkedHashMap<>();
        for (RuleEntity entity : def.getEntities()) {
            entityMap.put(entity.getAlias(), entity);
            for (RuleAttribute attribute : entity.getAttributes()) {
                attributeMap.put(attribute.getAttr(), attribute);
            }
        }
        Map<String, ResultDef> resultDefMap = new LinkedHashMap<>();
        for (ResultDef resultDef : def.getResultDefs()) {
            resultDefMap.put(resultDef.getKey(), resultDef);
        }
        ruleSet.setEntityMap(entityMap);
        ruleSet.setAttributeMap(attributeMap);
        ruleSet.setResultDefMap(resultDefMap);

        if (info == null) {
            RuleSetInfo empty = new RuleSetInfo();
            empty.setRuleSetType(type.getSeq());
            empty.setModifyUser(modifyUser);
            ruleSet.setRuleSetInfo(empty);
            ruleSet.setRuleSetContent(new RuleSetContent());
            return ruleSet;
        }

        RuleSetContent content = ruleSetContentService.db2content(info.getSeq());
        for (RuleTable table : content.getTables().values()) {
            table.setRuleSet(ruleSet);
        }
        ruleSet.setRuleSetInfo(info);
        ruleSet.setRuleSetContent(content);
        return ruleSet;
    }

    /** 构建规则集详情 DTO。 */
    public RuleSetDetailDto toDetailDto(RuleSet ruleSet) {
        RuleSetDetailDto dto = new RuleSetDetailDto();
        RuleSetTypeInfo type = ruleSet.getRuleSetTypeInfo();
        RuleSetInfo info = ruleSet.getRuleSetInfo();
        dto.setRuleType(type.getSeq());
        dto.setRuleKey(info != null ? info.getSeq() : null);
        dto.setRuleSetName(type.getRuleSetName());
        dto.setDescription(type.getDescription());
        dto.setVersion(info != null ? info.getSeq() : type.getCurRuleSetSeq());
        dto.setStatus(ruleSet.getStatus());
        dto.setDeployMethod(info != null ? info.getDeployMethod() : null);
        dto.setDeployTime(formatDate(info != null ? info.getDeployTime() : null));
        dto.setModifyUser(info != null ? info.getModifyUser() : null);
        dto.setModifyTime(formatDate(info != null ? info.getModifyTime() : null));
        dto.setApproveUser(info != null ? info.getApproveUser() : null);
        dto.setApproveTime(formatDate(info != null ? info.getApproveTime() : null));
        dto.setPreDeployTime(formatDate(info != null ? info.getPreDeployTime() : null));

        List<AttributeOptionDto> attributes = new ArrayList<>();
        for (RuleEntity entity : ruleSet.getEntityMap().values()) {
            for (RuleAttribute attribute : entity.getAttributes()) {
                attributes.add(toAttributeOption(attribute));
            }
        }
        dto.setAttributes(attributes);

        List<ResultDefInfoDto> resultDefs = new ArrayList<>();
        for (ResultDef resultDef : sortedResultDefs(ruleSet)) {
            ResultDefInfoDto item = new ResultDefInfoDto();
            item.setKey(resultDef.getKey());
            item.setSeq(resultDef.getSeq());
            item.setNote(resultDef.getNote());
            item.setScript(resultDef.getScript());
            item.setUnit(normalizeUnit(resultDef.getUnit()));
            item.setEnumKey(resultDef.getEnumKey());
            resultDefs.add(item);
        }
        dto.setResultDefs(resultDefs);

        List<RuleSetTableItemDto> tables = new ArrayList<>();
        for (RuleTable table : sortedTables(ruleSet)) {
            RuleSetTableItemDto item = new RuleSetTableItemDto();
            item.setKey(table.getKey());
            item.setName(table.getName());
            item.setSeq(table.getSeq());
            item.setStatus(table.getStatus());
            tables.add(item);
        }
        dto.setTables(tables);
        return dto;
    }

    public AttributeOptionDto toAttributeOption(RuleAttribute attribute) {
        AttributeOptionDto option = new AttributeOptionDto();
        option.setAttr(attribute.getAttr());
        option.setNote(attribute.getNote());
        option.setEnumKey(attribute.getEnumKey());
        option.setUnit(normalizeUnit(attribute.getUnit()));
        String paramType =
                OperatorRegistry.inferParamType(attribute.getAttr(), attribute.getDataType());
        option.setParamType(paramType);
        option.setParamTypeLabel(OperatorRegistry.paramTypeLabel(paramType));
        if (attribute.getEntity() != null) {
            option.setEntityAlias(attribute.getEntity().getAlias());
            option.setEntityNote(attribute.getEntity().getNote());
        }
        return option;
    }

    private static String normalizeUnit(String unit) {
        if (unit == null || unit.isBlank() || "null".equalsIgnoreCase(unit)) {
            return "空";
        }
        return unit;
    }

    /** 构建决策表只读/编辑网格 DTO。 */
    public DecisionTableDto toDecisionTableDto(RuleSet ruleSet, String tableKey) {
        RuleTable table = ruleSet.getTableMap().get(tableKey);
        if (table == null) {
            throw new WcsException("RULE_TABLE_NOT_FOUND", "决策表不存在：" + tableKey);
        }
        DecisionTableDto dto = new DecisionTableDto();
        dto.setRuleType(ruleSet.getRuleSetTypeInfo().getSeq());
        dto.setTableKey(table.getKey());
        dto.setTableName(table.getName());
        dto.setTableNote(table.getName());
        dto.setStatus(table.getStatus());
        dto.setRuleSetStatus(ruleSet.getStatus());

        List<ConditionDef> condDefs = sortedConditionDefs(table);
        List<ResultDef> resultDefs = sortedResultDefs(ruleSet);
        List<ConditionColumnDto> conditionColumns = new ArrayList<>();
        for (ConditionDef def : condDefs) {
            ConditionColumnDto col = new ConditionColumnDto();
            col.setKey(def.getKey());
            col.setSeq(def.getSeq());
            col.setAttributeKey(def.getAttribute() != null ? def.getAttribute().getAttr() : null);
            col.setNote(def.getAttribute() != null ? def.getAttribute().getNote() : null);
            String enumKey = def.getAttribute() != null ? def.getAttribute().getEnumKey() : null;
            col.setEnumKey(enumKey != null && !enumKey.isBlank() ? enumKey : null);
            if (def.getAttribute() != null) {
                col.setParamType(
                        OperatorRegistry.inferParamType(
                                def.getAttribute().getAttr(), def.getAttribute().getDataType()));
                col.setParamTypeLabel(OperatorRegistry.paramTypeLabel(col.getParamType()));
                String unit = def.getAttribute().getUnit();
                col.setUnit(unit != null && !"null".equalsIgnoreCase(unit) ? unit : null);
            } else {
                col.setParamType(OperatorRegistry.TYPE_STRING);
                col.setParamTypeLabel(OperatorRegistry.paramTypeLabel(OperatorRegistry.TYPE_STRING));
            }
            conditionColumns.add(col);
        }
        dto.setConditionColumns(conditionColumns);

        List<ResultColumnDto> resultColumns = new ArrayList<>();
        for (ResultDef resultDef : resultDefs) {
            ResultColumnDto col = new ResultColumnDto();
            col.setKey(resultDef.getKey());
            col.setSeq(resultDef.getSeq());
            col.setNote(resultDef.getNote());
            String enumKey = resultDef.getEnumKey();
            col.setEnumKey(enumKey != null && !enumKey.isBlank() ? enumKey : null);
            resultColumns.add(col);
        }
        dto.setResultColumns(resultColumns);

        List<DecisionTableRowDto> rows = new ArrayList<>();
        for (RuleRow row : sortedRows(table)) {
            DecisionTableRowDto rowDto = new DecisionTableRowDto();
            rowDto.setKey(row.getKey());
            rowDto.setSeq(row.getSeq());
            rowDto.setStatusCode(row.getStatusCode());
            List<String> conditionValues = new ArrayList<>();
            List<String> conditionDisplays = new ArrayList<>();
            List<String> operatorKeys = new ArrayList<>();
            for (ConditionDef def : condDefs) {
                ConditionCell cell = row.getConditionCellMap().get(def.getKey());
                if (cell == null) {
                    cell = new ConditionCell();
                    cell.setConditionDef(def);
                    cell.setOperator(OperatorRegistry.resolve("Others"));
                    cell.setValue(null);
                }
                conditionValues.add(cell.getValue());
                operatorKeys.add(cell.getOperator() != null ? cell.getOperator().getOperatorKey() : "Others");
                conditionDisplays.add(
                        cell.getOperator() != null ? cell.getOperator().getViewStr(cell.getValue()) : "");
            }
            rowDto.setConditionValues(conditionValues);
            rowDto.setConditionDisplays(conditionDisplays);
            rowDto.setOperatorKeys(operatorKeys);

            List<String> resultValues = new ArrayList<>();
            List<String> resultDisplays = new ArrayList<>();
            for (ResultDef resultDef : resultDefs) {
                ResultCell cell = row.getResultCellMap().get(resultDef.getKey());
                String value = cell != null ? cell.getValue() : "";
                resultValues.add(value);
                resultDisplays.add(formatEnumDisplay(resultDef.getEnumKey(), value));
            }
            rowDto.setResultValues(resultValues);
            rowDto.setResultDisplays(resultDisplays);
            rows.add(rowDto);
        }
        dto.setRows(rows);
        return dto;
    }

    public List<RuleTable> sortedTables(RuleSet ruleSet) {
        List<RuleTable> tables = new ArrayList<>(ruleSet.getTableMap().values());
        tables.sort(seqComparator(RuleTable::getSeq));
        return tables;
    }

    public List<ConditionDef> sortedConditionDefs(RuleTable table) {
        List<ConditionDef> list = new ArrayList<>(table.getConditionDefMap().values());
        list.sort(seqComparator(ConditionDef::getSeq));
        return list;
    }

    public List<ResultDef> sortedResultDefs(RuleSet ruleSet) {
        List<ResultDef> list = new ArrayList<>(ruleSet.getResultDefMap().values());
        list.sort(seqComparator(ResultDef::getSeq));
        return list;
    }

    public List<RuleRow> sortedRows(RuleTable table) {
        List<RuleRow> list = new ArrayList<>(table.getRowMap().values());
        list.sort(seqComparator(RuleRow::getSeq));
        return list;
    }

    public RuleSetTypeInfo requireType(String ruleType) {
        return ruleSetTypeInfoRepository
                .findById(ruleType)
                .orElseThrow(() -> new WcsException("RULE_TYPE_NOT_FOUND", "规则集类型不存在：" + ruleType));
    }

    private String formatEnumDisplay(String enumKey, String value) {
        if (value == null || value.isBlank()) {
            return value == null ? "" : value;
        }
        if (enumKey == null || enumKey.isBlank()) {
            return value;
        }
        try {
            String label = enumLoader.loadByName(enumKey).getDataMap().get(value);
            if (label == null || label.isBlank() || label.equals(value)) {
                return value;
            }
            return value + "(" + label + ")";
        } catch (Exception ex) {
            return value;
        }
    }

    private static String formatDate(Date date) {
        if (date == null) {
            return null;
        }
        return new SimpleDateFormat(ReuiConstants.DATE_TIME_FORMAT).format(date);
    }

    private static <T> Comparator<T> seqComparator(java.util.function.Function<T, String> seqGetter) {
        return (a, b) -> {
            Integer sa = parseSeq(seqGetter.apply(a));
            Integer sb = parseSeq(seqGetter.apply(b));
            return sa.compareTo(sb);
        };
    }

    private static Integer parseSeq(String seq) {
        try {
            return Integer.parseInt(seq);
        } catch (Exception ex) {
            return Integer.MAX_VALUE;
        }
    }
}
