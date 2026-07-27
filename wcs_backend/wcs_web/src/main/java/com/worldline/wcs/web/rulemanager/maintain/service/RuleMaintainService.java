package com.worldline.wcs.web.rulemanager.maintain.service;

import com.worldline.wcs.base.jpa.legacyframe.RuleSetInfo;
import com.worldline.wcs.base.jpa.legacyframe.RuleSetInfoRepository;
import com.worldline.wcs.base.jpa.legacyframe.RuleSetTypeInfo;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.base.security.UserContext;
import com.worldline.wcs.web.rulemanager.common.ReuiConstants;
import com.worldline.wcs.base.enums.EnumLoader;
import com.worldline.wcs.web.rulemanager.common.dto.AttributeOptionDto;
import com.worldline.wcs.web.rulemanager.common.dto.EnumOptionDto;
import com.worldline.wcs.web.rulemanager.common.dto.OperatorOptionDto;
import com.worldline.wcs.web.rulemanager.common.domain.ConditionCell;
import com.worldline.wcs.web.rulemanager.common.operator.RuleOperator;
import com.worldline.wcs.web.rulemanager.common.domain.ConditionDef;
import com.worldline.wcs.web.rulemanager.common.domain.ResultCell;
import com.worldline.wcs.web.rulemanager.common.domain.ResultDef;
import com.worldline.wcs.web.rulemanager.common.domain.RuleAttribute;
import com.worldline.wcs.web.rulemanager.common.domain.RuleRow;
import com.worldline.wcs.web.rulemanager.common.domain.RuleSet;
import com.worldline.wcs.web.rulemanager.common.domain.RuleTable;
import com.worldline.wcs.web.rulemanager.common.dto.DecisionTableDto;
import com.worldline.wcs.web.rulemanager.common.dto.RuleScriptDto;
import com.worldline.wcs.web.rulemanager.common.dto.RuleSetDetailDto;
import com.worldline.wcs.web.rulemanager.common.dto.RuleSetHistoryItemDto;
import com.worldline.wcs.web.rulemanager.common.dto.RuleSetTypeListItemDto;
import com.worldline.wcs.web.rulemanager.common.operator.OperatorRegistry;
import com.worldline.wcs.web.rulemanager.common.service.DroolsScriptService;
import com.worldline.wcs.web.rulemanager.common.service.RuleSetAssemblyService;
import com.worldline.wcs.web.rulemanager.common.service.RuleSetEditSessionService;
import com.worldline.wcs.web.rulemanager.common.service.RuleSetStatusService;
import com.worldline.wcs.web.rulemanager.maintain.dto.ConditionDefRequest;
import com.worldline.wcs.web.rulemanager.maintain.dto.DeployApplyRequest;
import com.worldline.wcs.web.rulemanager.maintain.dto.EditRowRequest;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

/**
 * 规则维护：编辑会话内决策表 CRUD、历史版本、脚本测试、部署申请。
 */
@Service
public class RuleMaintainService {

    private final RuleSetAssemblyService assemblyService;
    private final RuleSetEditSessionService sessionService;
    private final RuleSetStatusService statusService;
    private final DroolsScriptService droolsScriptService;
    private final RuleSetInfoRepository ruleSetInfoRepository;
    private final EnumLoader enumLoader;

    public RuleMaintainService(
            RuleSetAssemblyService assemblyService,
            RuleSetEditSessionService sessionService,
            RuleSetStatusService statusService,
            DroolsScriptService droolsScriptService,
            RuleSetInfoRepository ruleSetInfoRepository,
            EnumLoader enumLoader) {
        this.assemblyService = assemblyService;
        this.sessionService = sessionService;
        this.statusService = statusService;
        this.droolsScriptService = droolsScriptService;
        this.ruleSetInfoRepository = ruleSetInfoRepository;
        this.enumLoader = enumLoader;
    }

    public List<RuleSetTypeListItemDto> list() {
        return assemblyService.listTypes();
    }

    /** 打开当前版进入编辑会话。 */
    public RuleSetDetailDto openEdit(String ruleType) {
        String userId = UserContext.currentUserIdOrSystem();
        sessionService.assertNoForeignSession(ruleType, userId);
        RuleSet existing = sessionService.get(ruleType);
        if (existing != null) {
            return assemblyService.toDetailDto(existing);
        }
        RuleSetTypeInfo type = assemblyService.requireType(ruleType);
        if (type.getPreRuleSetSeq() != null && !type.getPreRuleSetSeq().isBlank()) {
            throw new WcsException("RULE_PENDING_DEPLOY", "已存在待发布版本");
        }
        RuleSet ruleSet = assemblyService.getCurrentRuleSetForView(ruleType);
        RuleSetInfo temp = copyAsEditInfo(ruleSet.getRuleSetInfo(), type.getSeq(), userId);
        ruleSet.setRuleSetInfo(temp);
        ruleSet.setStatus(ReuiConstants.RULE_STATUS_UNMODIFIED);
        sessionService.put(ruleType, ruleSet, userId);
        return assemblyService.toDetailDto(ruleSet);
    }

    /** 从历史版本打开编辑。 */
    public RuleSetDetailDto openHistoryEdit(String ruleType, String ruleKey) {
        String userId = UserContext.currentUserIdOrSystem();
        sessionService.assertNoForeignSession(ruleType, userId);
        if (sessionService.get(ruleType) != null) {
            throw new WcsException("RULE_EDIT_EXISTS", "已存在该规则集的编辑版本 请先放弃修改!");
        }
        RuleSetTypeInfo type = assemblyService.requireType(ruleType);
        if (type.getPreRuleSetSeq() != null && !type.getPreRuleSetSeq().isBlank()) {
            throw new WcsException("RULE_PENDING_DEPLOY", "已存在待发布版本!");
        }
        RuleSet ruleSet = assemblyService.getRuleSetByVersion(ruleType, ruleKey, userId);
        RuleSetInfo temp = copyAsEditInfo(ruleSet.getRuleSetInfo(), type.getSeq(), userId);
        ruleSet.setRuleSetInfo(temp);
        sessionService.put(ruleType, ruleSet, userId);
        return assemblyService.toDetailDto(ruleSet);
    }

    public void reset(String ruleType) {
        requireOwned(ruleType);
        sessionService.remove(ruleType);
    }

    public RuleSetDetailDto detail(String ruleType) {
        return assemblyService.toDetailDto(requireOwned(ruleType));
    }

    public DecisionTableDto table(String ruleType, String tableKey) {
        return assemblyService.toDecisionTableDto(requireOwned(ruleType), tableKey);
    }

    public RuleSetDetailDto createTable(String ruleType, String tableName) {
        RuleSet ruleSet = requireOwned(ruleType);
        statusService.markModified(ruleSet);
        RuleTable table = new RuleTable();
        table.setKey("Table_" + newId());
        table.setName(tableName == null || tableName.isBlank() ? "NewTable" : tableName);
        table.setSeq(String.valueOf(nextTableSeq(ruleSet)));
        table.setStatus(ReuiConstants.TABLE_STATUS_ADDED);
        table.setRuleSet(ruleSet);
        ruleSet.getTableMap().put(table.getKey(), table);
        return assemblyService.toDetailDto(ruleSet);
    }

    public RuleSetDetailDto removeTable(String ruleType, String tableKey) {
        RuleSet ruleSet = requireOwned(ruleType);
        RuleTable table = requireTable(ruleSet, tableKey);
        statusService.markModified(ruleSet);
        if (ReuiConstants.TABLE_STATUS_ADDED.equals(table.getStatus())) {
            ruleSet.getTableMap().remove(tableKey);
        } else {
            statusService.tableRemoved(table);
        }
        return assemblyService.toDetailDto(ruleSet);
    }

    public RuleSetDetailDto modifyTableName(String ruleType, String tableKey, String tableName) {
        RuleSet ruleSet = requireOwned(ruleType);
        RuleTable table = requireTable(ruleSet, tableKey);
        statusService.markModified(ruleSet);
        statusService.tableModified(table);
        table.setName(tableName);
        return assemblyService.toDetailDto(ruleSet);
    }

    public DecisionTableDto addConditionDef(ConditionDefRequest request) {
        RuleSet ruleSet = requireOwned(request.getRuleType());
        RuleTable table = requireTable(ruleSet, request.getTableKey());
        RuleAttribute attribute = ruleSet.getAttributeMap().get(request.getAttributeKey());
        if (attribute == null) {
            throw new WcsException("RULE_ATTR_NOT_FOUND", "属性不存在：" + request.getAttributeKey());
        }
        statusService.markModified(ruleSet);
        statusService.tableModified(table);
        ConditionDef def = new ConditionDef();
        def.setKey("ConditionDef_" + newId());
        def.setSeq(String.valueOf(table.getConditionDefMap().size() + 1));
        def.setAttribute(attribute);
        table.getConditionDefMap().put(def.getKey(), def);
        // 对齐旧 RuleSetHandler：已有行补默认 Others 单元格，否则落库会丢列
        for (RuleRow row : table.getRowMap().values()) {
            ConditionCell cell = new ConditionCell();
            cell.setConditionDef(def);
            cell.setOperator(OperatorRegistry.resolve("Others"));
            cell.setValue(null);
            row.getConditionCellMap().put(def.getKey(), cell);
        }
        return assemblyService.toDecisionTableDto(ruleSet, table.getKey());
    }

    public DecisionTableDto removeConditionDef(ConditionDefRequest request) {
        RuleSet ruleSet = requireOwned(request.getRuleType());
        RuleTable table = requireTable(ruleSet, request.getTableKey());
        statusService.markModified(ruleSet);
        statusService.tableModified(table);
        table.getConditionDefMap().remove(request.getConditionDefKey());
        for (RuleRow row : table.getRowMap().values()) {
            row.getConditionCellMap().remove(request.getConditionDefKey());
        }
        reseqConditionDefs(table);
        return assemblyService.toDecisionTableDto(ruleSet, table.getKey());
    }

    public DecisionTableDto moveConditionDef(String ruleType, String tableKey, String conditionDefKey, boolean up) {
        RuleSet ruleSet = requireOwned(ruleType);
        RuleTable table = requireTable(ruleSet, tableKey);
        List<ConditionDef> defs = assemblyService.sortedConditionDefs(table);
        int index = -1;
        for (int i = 0; i < defs.size(); i++) {
            if (defs.get(i).getKey().equals(conditionDefKey)) {
                index = i;
                break;
            }
        }
        if (index < 0) {
            throw new WcsException("RULE_COND_DEF_NOT_FOUND", "条件列不存在");
        }
        int target = up ? index - 1 : index + 1;
        if (target < 0 || target >= defs.size()) {
            return assemblyService.toDecisionTableDto(ruleSet, tableKey);
        }
        statusService.markModified(ruleSet);
        statusService.tableModified(table);
        ConditionDef a = defs.get(index);
        ConditionDef b = defs.get(target);
        String seq = a.getSeq();
        a.setSeq(b.getSeq());
        b.setSeq(seq);
        return assemblyService.toDecisionTableDto(ruleSet, tableKey);
    }

    public DecisionTableDto addRow(String ruleType, String tableKey) {
        RuleSet ruleSet = requireOwned(ruleType);
        RuleTable table = requireTable(ruleSet, tableKey);
        statusService.markModified(ruleSet);
        statusService.tableModified(table);
        RuleRow row = newEmptyRow(ruleSet, table, String.valueOf(nextRowSeq(table)));
        row.setStatusCode("create");
        table.getRowMap().put(row.getKey(), row);
        return assemblyService.toDecisionTableDto(ruleSet, tableKey);
    }

    public DecisionTableDto editRow(EditRowRequest request) {
        RuleSet ruleSet = requireOwned(request.getRuleType());
        RuleTable table = requireTable(ruleSet, request.getTableKey());
        RuleRow row = table.getRowMap().get(request.getRowKey());
        if (row == null) {
            throw new WcsException("RULE_ROW_NOT_FOUND", "行不存在");
        }
        statusService.markModified(ruleSet);
        statusService.tableModified(table);
        // 对齐旧 RuleSetHandler：create/newAndUpdate → newAndUpdate，否则 modify
        String status = row.getStatusCode();
        if ("create".equals(status) || "newAndUpdate".equals(status)) {
            row.setStatusCode("newAndUpdate");
        } else {
            row.setStatusCode("modify");
        }
        List<ConditionDef> defs = assemblyService.sortedConditionDefs(table);
        for (int i = 0; i < defs.size(); i++) {
            ConditionDef def = defs.get(i);
            ConditionCell cell = row.getConditionCellMap().computeIfAbsent(def.getKey(), k -> {
                ConditionCell created = new ConditionCell();
                created.setConditionDef(def);
                return created;
            });
            String opKey = i < request.getOperatorKeys().size() ? request.getOperatorKeys().get(i) : "Others";
            String value = i < request.getConditionValues().size() ? request.getConditionValues().get(i) : null;
            cell.setOperator(OperatorRegistry.resolve(opKey));
            cell.setValue(value);
        }
        List<ResultDef> results = assemblyService.sortedResultDefs(ruleSet);
        for (int i = 0; i < results.size(); i++) {
            ResultDef resultDef = results.get(i);
            ResultCell cell = row.getResultCellMap().computeIfAbsent(resultDef.getKey(), k -> {
                ResultCell created = new ResultCell();
                created.setResultDef(resultDef);
                return created;
            });
            cell.setValue(i < request.getResultValues().size() ? request.getResultValues().get(i) : null);
        }
        return assemblyService.toDecisionTableDto(ruleSet, request.getTableKey());
    }

    public DecisionTableDto removeRow(String ruleType, String tableKey, String rowKey) {
        RuleSet ruleSet = requireOwned(ruleType);
        RuleTable table = requireTable(ruleSet, tableKey);
        RuleRow row = table.getRowMap().get(rowKey);
        if (row == null) {
            throw new WcsException("RULE_ROW_NOT_FOUND", "行不存在");
        }
        statusService.markModified(ruleSet);
        statusService.tableModified(table);
        row.setStatusCode("delete");
        return assemblyService.toDecisionTableDto(ruleSet, tableKey);
    }

    public DecisionTableDto recoverRow(String ruleType, String tableKey, String rowKey) {
        RuleSet ruleSet = requireOwned(ruleType);
        RuleTable table = requireTable(ruleSet, tableKey);
        RuleRow row = table.getRowMap().get(rowKey);
        if (row == null) {
            throw new WcsException("RULE_ROW_NOT_FOUND", "行不存在");
        }
        statusService.markModified(ruleSet);
        statusService.tableModified(table);
        row.setStatusCode(null);
        return assemblyService.toDecisionTableDto(ruleSet, tableKey);
    }

    public DecisionTableDto copyRow(String ruleType, String tableKey, String rowKey) {
        RuleSet ruleSet = requireOwned(ruleType);
        RuleTable table = requireTable(ruleSet, tableKey);
        RuleRow source = table.getRowMap().get(rowKey);
        if (source == null) {
            throw new WcsException("RULE_ROW_NOT_FOUND", "行不存在");
        }
        statusService.markModified(ruleSet);
        statusService.tableModified(table);
        RuleRow copy = newEmptyRow(ruleSet, table, String.valueOf(nextRowSeq(table)));
        for (var entry : source.getConditionCellMap().entrySet()) {
            ConditionCell src = entry.getValue();
            ConditionCell cell = new ConditionCell();
            cell.setConditionDef(src.getConditionDef());
            cell.setOperator(src.getOperator());
            cell.setValue(src.getValue());
            copy.getConditionCellMap().put(entry.getKey(), cell);
        }
        for (var entry : source.getResultCellMap().entrySet()) {
            ResultCell src = entry.getValue();
            ResultCell cell = new ResultCell();
            cell.setResultDef(src.getResultDef());
            cell.setValue(src.getValue());
            copy.getResultCellMap().put(entry.getKey(), cell);
        }
        copy.setStatusCode("create");
        table.getRowMap().put(copy.getKey(), copy);
        return assemblyService.toDecisionTableDto(ruleSet, tableKey);
    }

    public DecisionTableDto moveRow(String ruleType, String tableKey, String rowKey, boolean up) {
        RuleSet ruleSet = requireOwned(ruleType);
        RuleTable table = requireTable(ruleSet, tableKey);
        List<RuleRow> rows = assemblyService.sortedRows(table);
        int index = -1;
        for (int i = 0; i < rows.size(); i++) {
            if (rows.get(i).getKey().equals(rowKey)) {
                index = i;
                break;
            }
        }
        if (index < 0) {
            throw new WcsException("RULE_ROW_NOT_FOUND", "行不存在");
        }
        int target = up ? index - 1 : index + 1;
        if (target < 0 || target >= rows.size()) {
            return assemblyService.toDecisionTableDto(ruleSet, tableKey);
        }
        statusService.markModified(ruleSet);
        statusService.tableModified(table);
        String seq = rows.get(index).getSeq();
        rows.get(index).setSeq(rows.get(target).getSeq());
        rows.get(target).setSeq(seq);
        return assemblyService.toDecisionTableDto(ruleSet, tableKey);
    }

    public DecisionTableDto moveRowTo(String ruleType, String tableKey, String rowKey, int targetSeq) {
        RuleSet ruleSet = requireOwned(ruleType);
        RuleTable table = requireTable(ruleSet, tableKey);
        RuleRow row = table.getRowMap().get(rowKey);
        if (row == null) {
            throw new WcsException("RULE_ROW_NOT_FOUND", "行不存在");
        }
        statusService.markModified(ruleSet);
        statusService.tableModified(table);
        List<RuleRow> rows = assemblyService.sortedRows(table);
        rows.removeIf(r -> r.getKey().equals(rowKey));
        int insertAt = Math.max(0, Math.min(targetSeq - 1, rows.size()));
        rows.add(insertAt, row);
        for (int i = 0; i < rows.size(); i++) {
            rows.get(i).setSeq(String.valueOf(i + 1));
        }
        return assemblyService.toDecisionTableDto(ruleSet, tableKey);
    }

    public List<RuleSetHistoryItemDto> history(String ruleType) {
        List<RuleSetInfo> infos = ruleSetInfoRepository.findByRuleSetTypeOrderByModifyTimeDesc(ruleType);
        SimpleDateFormat fmt = new SimpleDateFormat(ReuiConstants.DATE_TIME_FORMAT);
        List<RuleSetHistoryItemDto> list = new ArrayList<>();
        for (RuleSetInfo info : infos) {
            RuleSetHistoryItemDto item = new RuleSetHistoryItemDto();
            item.setRuleKey(info.getSeq());
            item.setModifyUser(info.getModifyUser());
            item.setModifyTime(info.getModifyTime() == null ? null : fmt.format(info.getModifyTime()));
            item.setApproveUser(info.getApproveUser());
            item.setApproveTime(info.getApproveTime() == null ? null : fmt.format(info.getApproveTime()));
            item.setDeployMethod(info.getDeployMethod());
            item.setDeployTime(info.getDeployTime() == null ? null : fmt.format(info.getDeployTime()));
            list.add(item);
        }
        return list;
    }

    public RuleScriptDto script(String ruleType) {
        return droolsScriptService.buildScriptView(requireOwned(ruleType));
    }

    public RuleSetDetailDto deployApply(DeployApplyRequest request) {
        RuleSet ruleSet = requireOwned(request.getRuleType());
        RuleScriptDto script = droolsScriptService.buildScriptView(ruleSet);
        if (!ReuiConstants.RULE_CHECK_SUCCESS.equals(script.getCheckResult())) {
            throw new WcsException("RULE_SCRIPT_INVALID", script.getCheckResult());
        }
        RuleSetInfo info = ruleSet.getRuleSetInfo();
        info.setDeployMethod(request.getDeployMethod());
        if (ReuiConstants.DEPLOY_METHOD_DELAY.equals(request.getDeployMethod())) {
            if (request.getDeployDate() == null || request.getDeployDate().isBlank()) {
                throw new WcsException("RULE_DEPLOY_DATE_REQUIRED", "指定时间发布时必须填写发布日期");
            }
        }
        if (request.getDeployDate() != null && !request.getDeployDate().isBlank()) {
            try {
                Date date = new SimpleDateFormat("yyyy-MM-dd").parse(request.getDeployDate());
                info.setPreDeployTime(date);
            } catch (ParseException ex) {
                throw new WcsException("RULE_DEPLOY_DATE_INVALID", "发布日期格式应为 yyyy-MM-dd");
            }
        }
        statusService.deployApply(ruleSet);
        return assemblyService.toDetailDto(ruleSet);
    }

    public RuleSetDetailDto cancelDeployApply(String ruleType) {
        RuleSet ruleSet = requireOwned(ruleType);
        statusService.cancelDeployApply(ruleSet);
        return assemblyService.toDetailDto(ruleSet);
    }

    public List<AttributeOptionDto> listAttributes(String ruleType) {
        RuleSet ruleSet = requireOwned(ruleType);
        List<AttributeOptionDto> options = new ArrayList<>();
        for (RuleAttribute attribute : ruleSet.getAttributeMap().values()) {
            options.add(assemblyService.toAttributeOption(attribute));
        }
        return options;
    }

    public List<OperatorOptionDto> listOperators(String paramType) {
        String type = OperatorRegistry.normalizeParamType(paramType);
        List<OperatorOptionDto> options = new ArrayList<>();
        for (RuleOperator operator : OperatorRegistry.listByParamType(type)) {
            OperatorOptionDto option = new OperatorOptionDto();
            option.setKey(operator.getOperatorKey());
            option.setNote(operator.getNote());
            option.setNoParams(operator.isNoParams());
            option.setParamType(type);
            options.add(option);
        }
        return options;
    }

    public List<EnumOptionDto> listEnumOptions(String enumKey) {
        if (enumKey == null || enumKey.isBlank()) {
            return List.of();
        }
        try {
            List<EnumOptionDto> options = new ArrayList<>();
            for (EnumLoader.EnumEntry entry : enumLoader.loadByName(enumKey).getData()) {
                String id = entry.id();
                if (id == null || id.isBlank()) {
                    continue;
                }
                String value = entry.value();
                String label =
                        value == null || value.isBlank() ? id : id + "(" + value + ")";
                options.add(new EnumOptionDto(id, label));
            }
            return options;
        } catch (Exception ex) {
            throw new WcsException(
                    "RULE_ENUM_LOAD_FAILED",
                    "加载枚举失败：" + enumKey + "，" + ex.getMessage());
        }
    }

    private RuleSetInfo copyAsEditInfo(RuleSetInfo source, String typeSeq, String userId) {
        RuleSetInfo temp = new RuleSetInfo();
        temp.setRuleSetType(typeSeq);
        temp.setModifyUser(userId);
        temp.setModifyTime(new Date());
        if (source != null) {
            temp.setDeployMethod(source.getDeployMethod());
            temp.setDeployTime(source.getDeployTime());
            temp.setPreDeployTime(source.getPreDeployTime());
            temp.setApproveUser(source.getApproveUser());
            temp.setApproveTime(source.getApproveTime());
        }
        return temp;
    }

    private RuleSet requireOwned(String ruleType) {
        String userId = UserContext.currentUserIdOrSystem();
        RuleSet ruleSet = sessionService.require(ruleType);
        String modifyUser =
                ruleSet.getRuleSetInfo() != null ? ruleSet.getRuleSetInfo().getModifyUser() : null;
        if (modifyUser != null && !modifyUser.equals(userId)) {
            throw new WcsException("RULE_EDIT_FORBIDDEN", "仅修改人可维护该规则集草稿");
        }
        String editor = sessionService.getEditor(ruleType);
        if (editor != null && !editor.equals(userId)) {
            throw new WcsException("RULE_EDIT_FORBIDDEN", "仅修改人可维护该规则集草稿");
        }
        return ruleSet;
    }

    private RuleTable requireTable(RuleSet ruleSet, String tableKey) {
        RuleTable table = ruleSet.getTableMap().get(tableKey);
        if (table == null) {
            throw new WcsException("RULE_TABLE_NOT_FOUND", "决策表不存在：" + tableKey);
        }
        return table;
    }

    private RuleRow newEmptyRow(RuleSet ruleSet, RuleTable table, String seq) {
        RuleRow row = new RuleRow();
        row.setKey("Row_" + newId());
        row.setSeq(seq);
        row.setTable(table);
        for (ConditionDef def : table.getConditionDefMap().values()) {
            ConditionCell cell = new ConditionCell();
            cell.setConditionDef(def);
            cell.setOperator(OperatorRegistry.resolve("Others"));
            row.getConditionCellMap().put(def.getKey(), cell);
        }
        for (ResultDef resultDef : ruleSet.getResultDefMap().values()) {
            ResultCell cell = new ResultCell();
            cell.setResultDef(resultDef);
            row.getResultCellMap().put(resultDef.getKey(), cell);
        }
        return row;
    }

    private int nextTableSeq(RuleSet ruleSet) {
        return ruleSet.getTableMap().values().stream()
                        .map(RuleTable::getSeq)
                        .mapToInt(this::safeInt)
                        .max()
                        .orElse(0)
                + 1;
    }

    private int nextRowSeq(RuleTable table) {
        return table.getRowMap().values().stream()
                        .map(RuleRow::getSeq)
                        .mapToInt(this::safeInt)
                        .max()
                        .orElse(0)
                + 1;
    }

    private void reseqConditionDefs(RuleTable table) {
        List<ConditionDef> defs = new ArrayList<>(table.getConditionDefMap().values());
        defs.sort(Comparator.comparingInt(d -> safeInt(d.getSeq())));
        for (int i = 0; i < defs.size(); i++) {
            defs.get(i).setSeq(String.valueOf(i + 1));
        }
    }

    private int safeInt(String value) {
        try {
            return Integer.parseInt(value);
        } catch (Exception ex) {
            return 0;
        }
    }

    private static String newId() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
