package com.worldline.wcs.web.rulemanager.dataselector.service;

import com.worldline.wcs.base.jpa.dataselector.DataSelectorColumn;
import com.worldline.wcs.base.jpa.dataselector.DataSelectorColumnRepository;
import com.worldline.wcs.base.jpa.dataselector.DataSelectorRow;
import com.worldline.wcs.base.jpa.dataselector.DataSelectorRowRepository;
import com.worldline.wcs.base.jpa.dataselector.DataSelectorTable;
import com.worldline.wcs.base.jpa.dataselector.DataSelectorTableRepository;
import com.worldline.wcs.base.jpa.legacycss.FormatTemplate;
import com.worldline.wcs.base.jpa.legacycss.FormatTemplateRepository;
import com.worldline.wcs.base.jpa.legacyframe.ContentTemplate;
import com.worldline.wcs.base.jpa.legacyframe.ContentTemplateRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.rulemanager.dataselector.DataSelectorConditionDefs;
import com.worldline.wcs.web.rulemanager.dataselector.DataSelectorConditionDefs.ConditionDef;
import com.worldline.wcs.web.rulemanager.dataselector.DataSelectorWhereSqlBuilder;
import com.worldline.wcs.web.rulemanager.dataselector.dto.ConditionColumnInput;
import com.worldline.wcs.web.rulemanager.dataselector.dto.ConditionColumnViewDto;
import com.worldline.wcs.web.rulemanager.dataselector.dto.ConditionDefDto;
import com.worldline.wcs.web.rulemanager.dataselector.dto.DataSelectorListResponse;
import com.worldline.wcs.web.rulemanager.dataselector.dto.DataSelectorRowDetailDto;
import com.worldline.wcs.web.rulemanager.dataselector.dto.DataSelectorRowListItemDto;
import com.worldline.wcs.web.rulemanager.dataselector.dto.DataSelectorSaveRequest;
import com.worldline.wcs.web.rulemanager.dataselector.dto.ResultOptionDto;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 短信/信函规则（DataSelector 条件行）共享业务服务。
 * <p>按 tableId 读写 CT_DATA_SELECTOR_*，并根据 TABLE_TYPE 选择结果模板源。
 */
@Service
public class DataSelectorConditionService {

    private static final Pattern INT_PATTERN = Pattern.compile("^\\d*$");
    private static final Pattern DATE_PATTERN = Pattern.compile("^\\d{4}-\\d{1,2}-\\d{1,2}$");
    private static final Pattern TIMESTAMP_PATTERN =
            Pattern.compile("^\\d{4}-\\d{1,2}-\\d{1,2}(\\s{1}\\d{1,2}:\\d{1,2}:\\d{1,2})?$");
    private static final Pattern DECIMAL_PATTERN = Pattern.compile("^\\d+(\\.\\d{0,2}){0,1}$");
    private static final Pattern WHITESPACE = Pattern.compile("\\s+");

    private final DataSelectorTableRepository tableRepository;
    private final DataSelectorRowRepository rowRepository;
    private final DataSelectorColumnRepository columnRepository;
    private final ContentTemplateRepository contentTemplateRepository;
    private final FormatTemplateRepository formatTemplateRepository;
    private final DataSelectorWhereSqlBuilder whereSqlBuilder;

    public DataSelectorConditionService(
            DataSelectorTableRepository tableRepository,
            DataSelectorRowRepository rowRepository,
            DataSelectorColumnRepository columnRepository,
            ContentTemplateRepository contentTemplateRepository,
            FormatTemplateRepository formatTemplateRepository,
            DataSelectorWhereSqlBuilder whereSqlBuilder) {
        this.tableRepository = tableRepository;
        this.rowRepository = rowRepository;
        this.columnRepository = columnRepository;
        this.contentTemplateRepository = contentTemplateRepository;
        this.formatTemplateRepository = formatTemplateRepository;
        this.whereSqlBuilder = whereSqlBuilder;
    }

    /** 条件列元数据。 */
    public List<ConditionDefDto> conditionDefs() {
        return toDefDtos();
    }

    /** 按映射表类型返回结果模板下拉。 */
    public List<ResultOptionDto> resultOptions(String tableId) {
        DataSelectorTable table = requireTable(tableId);
        return loadResultOptions(table.getTableType());
    }

    /** 列表：表头信息 + 全部规则行（无分页，对齐旧 ListCondition）。 */
    @Transactional(readOnly = true)
    public DataSelectorListResponse list(String tableId) {
        DataSelectorTable table = requireTable(tableId);
        List<DataSelectorRow> rows =
                rowRepository.findByDataSelectorTableOrderByCreateTimeAsc(tableId);
        List<DataSelectorColumn> allColumns = columnRepository.findByTableId(tableId);
        Map<String, Map<String, ConditionColumnViewDto>> columnsByRow = groupColumns(allColumns);

        List<DataSelectorRowListItemDto> items = new ArrayList<>();
        for (DataSelectorRow row : rows) {
            items.add(
                    new DataSelectorRowListItemDto(
                            row.getRowId(),
                            row.getRowResult(),
                            row.getRowResultName(),
                            row.getObType(),
                            columnsByRow.getOrDefault(row.getRowId(), Map.of())));
        }
        return new DataSelectorListResponse(
                table.getTableId(),
                table.getTableName(),
                table.getTableType(),
                toDefDtos(),
                items);
    }

    /** 编辑回填。 */
    @Transactional(readOnly = true)
    public DataSelectorRowDetailDto detail(String tableId, String rowId) {
        DataSelectorTable table = requireTable(tableId);
        DataSelectorRow row = requireRow(tableId, rowId);
        Map<String, ConditionColumnViewDto> cols = new LinkedHashMap<>();
        for (DataSelectorColumn c : columnRepository.findByRowId(rowId)) {
            cols.put(
                    c.getColumnName(),
                    new ConditionColumnViewDto(
                            c.getColumnName(),
                            c.getColumnOperator(),
                            c.getColumnValue(),
                            c.getColumnType()));
        }
        return new DataSelectorRowDetailDto(
                table.getTableId(),
                table.getTableName(),
                table.getTableType(),
                row.getRowId(),
                row.getRowResult(),
                row.getRowResultName(),
                row.getObType(),
                toDefDtos(),
                cols,
                loadResultOptions(table.getTableType()));
    }

    /** 新增规则行。 */
    @Transactional
    public void create(String tableId, DataSelectorSaveRequest request) {
        DataSelectorTable table = requireTable(tableId);
        List<DataSelectorColumn> columns = buildColumns(tableId, request);
        String whereSql = buildWhere(columns);

        Date now = new Date();
        DataSelectorRow row = new DataSelectorRow();
        row.setRowId(newId());
        row.setDataSelectorTable(tableId);
        row.setObType(table.getTableType());
        row.setRowResult(requireText(request.resultId(), "选择结果不能为空"));
        row.setRowResultName(requireText(request.resultName(), "选择结果名称不能为空"));
        row.setWhereSql(whereSql);
        row.setCreateTime(now);
        row.setModifyTime(now);
        rowRepository.save(row);

        for (DataSelectorColumn column : columns) {
            column.setColumnId(newId());
            column.setRowId(row.getRowId());
            columnRepository.save(column);
        }
    }

    /** 更新规则行：先删旧列再写新列。 */
    @Transactional
    public void update(String tableId, String rowId, DataSelectorSaveRequest request) {
        DataSelectorTable table = requireTable(tableId);
        DataSelectorRow row = requireRow(tableId, rowId);
        List<DataSelectorColumn> columns = buildColumns(tableId, request);
        String whereSql = buildWhere(columns);

        row.setObType(table.getTableType());
        row.setRowResult(requireText(request.resultId(), "选择结果不能为空"));
        row.setRowResultName(requireText(request.resultName(), "选择结果名称不能为空"));
        row.setWhereSql(whereSql);
        row.setModifyTime(new Date());
        rowRepository.save(row);

        columnRepository.deleteByRowId(rowId);
        for (DataSelectorColumn column : columns) {
            column.setColumnId(newId());
            column.setRowId(rowId);
            columnRepository.save(column);
        }
    }

    /** 删除规则行及其条件列。 */
    @Transactional
    public void delete(String tableId, String rowId) {
        requireRow(tableId, rowId);
        columnRepository.deleteByRowId(rowId);
        rowRepository.deleteById(rowId);
    }

    private List<DataSelectorColumn> buildColumns(String tableId, DataSelectorSaveRequest request) {
        if (request == null) {
            throw new WcsException("DATA_SELECTOR_INVALID", "请求不能为空");
        }
        List<ConditionColumnInput> inputs =
                request.conditions() == null ? List.of() : request.conditions();
        Map<String, ConditionColumnInput> byName = new HashMap<>();
        for (ConditionColumnInput input : inputs) {
            if (input == null || input.name() == null) {
                continue;
            }
            byName.put(input.name(), input);
        }

        List<DataSelectorColumn> columns = new ArrayList<>();
        int filled = 0;
        for (ConditionDef def : DataSelectorConditionDefs.all()) {
            ConditionColumnInput input = byName.get(def.name());
            String value = input == null ? "" : nullToEmpty(input.value());
            String operator = input == null ? "" : nullToEmpty(input.operator());
            operator = unescapeOperator(operator);

            String compact = WHITESPACE.matcher(value).replaceAll("");
            if (compact.isEmpty()) {
                if (def.required()) {
                    // 旧 Add 页对逾期天数做前端必填；RISK_LEVEL 有默认选项通常非空。
                    // Update 页对 need=true 的 input 校验；RISK_LEVEL/LOW_RISK_FLAG 是 select 不走 need 属性。
                    // 这里对 Integer 必填列（逾期天数）强制非空，与 AddCondition 前端一致。
                    if ("Integer".equals(def.type())) {
                        throw new WcsException(
                                "DATA_SELECTOR_REQUIRED", "[" + def.label() + "]不能为空");
                    }
                }
                continue;
            }
            // 空运算符表示本列不参与筛选（免电催下拉首项为空白）
            if (operator.isEmpty()) {
                continue;
            }
            filled++;
            validateValue(def, value);
            DataSelectorColumn column = new DataSelectorColumn();
            column.setTableId(tableId);
            column.setColumnName(def.columnName());
            column.setColumnType(def.type());
            column.setColumnOperator(operator);
            column.setColumnValue(value.trim());
            columns.add(column);
        }
        if (filled > DataSelectorConditionDefs.MAX_CONDITION_COLUMNS) {
            throw new WcsException("DATA_SELECTOR_TOO_MANY", "条件列过多，最多 7 个");
        }
        if (columns.isEmpty()) {
            throw new WcsException("DATA_SELECTOR_EMPTY_WHERE", "至少需要一个有效条件");
        }
        return columns;
    }

    private String buildWhere(List<DataSelectorColumn> columns) {
        List<String> predicates = new ArrayList<>();
        for (DataSelectorColumn column : columns) {
            predicates.add(
                    whereSqlBuilder.toPredicate(
                            column.getColumnName(),
                            column.getColumnType(),
                            column.getColumnOperator(),
                            column.getColumnValue()));
        }
        return whereSqlBuilder.joinAndValidate(predicates);
    }

    private void validateValue(ConditionDef def, String value) {
        String[] parts = value.split(",");
        String singleLen = def.singleLength() == null ? "" : def.singleLength();
        for (String part : parts) {
            String p = part.trim();
            if (!singleLen.isEmpty() && p.length() > Integer.parseInt(singleLen)) {
                throw new WcsException("DATA_SELECTOR_VALUE_ERROR", "[" + def.label() + "]取值错误");
            }
            Pattern pattern =
                    switch (def.type()) {
                        case "Integer" -> INT_PATTERN;
                        case "Date" -> DATE_PATTERN;
                        case "Timestamp" -> TIMESTAMP_PATTERN;
                        case "BigDecimal" -> DECIMAL_PATTERN;
                        default -> null;
                    };
            if (pattern != null && !pattern.matcher(p).matches()) {
                throw new WcsException("DATA_SELECTOR_VALUE_ERROR", "[" + def.label() + "]取值错误");
            }
        }
    }

    private List<ResultOptionDto> loadResultOptions(String tableType) {
        if (DataSelectorConditionDefs.TYPE_SMS.equals(tableType)) {
            List<ContentTemplate> templates =
                    contentTemplateRepository.findByContentTypeOrderByContentTemplateIdAsc(
                            DataSelectorConditionDefs.TYPE_SMS);
            List<ResultOptionDto> options = new ArrayList<>();
            for (ContentTemplate t : templates) {
                options.add(
                        new ResultOptionDto(t.getContentTemplateId(), t.getContentTemplateName()));
            }
            return options;
        }
        if (DataSelectorConditionDefs.TYPE_LETTER.equals(tableType)) {
            List<FormatTemplate> templates =
                    formatTemplateRepository.findByTemplateTypeOrderByTemplateCodeAsc(
                            DataSelectorConditionDefs.TYPE_LETTER);
            List<ResultOptionDto> options = new ArrayList<>();
            for (FormatTemplate t : templates) {
                options.add(new ResultOptionDto(t.getTemplateCode(), t.getTemplateName()));
            }
            return options;
        }
        throw new WcsException("DATA_SELECTOR_TABLE_TYPE", "不支持的映射表类型：" + tableType);
    }

    private DataSelectorTable requireTable(String tableId) {
        return tableRepository
                .findById(tableId)
                .orElseThrow(
                        () ->
                                new WcsException(
                                        "DATA_SELECTOR_TABLE_NOT_FOUND", "映射表不存在：" + tableId));
    }

    private DataSelectorRow requireRow(String tableId, String rowId) {
        DataSelectorRow row =
                rowRepository
                        .findById(rowId)
                        .orElseThrow(
                                () ->
                                        new WcsException(
                                                "DATA_SELECTOR_ROW_NOT_FOUND", "规则行不存在"));
        if (!tableId.equals(row.getDataSelectorTable())) {
            throw new WcsException("DATA_SELECTOR_ROW_MISMATCH", "规则行不属于当前映射表");
        }
        return row;
    }

    private static Map<String, Map<String, ConditionColumnViewDto>> groupColumns(
            List<DataSelectorColumn> allColumns) {
        Map<String, Map<String, ConditionColumnViewDto>> result = new HashMap<>();
        for (DataSelectorColumn c : allColumns) {
            result.computeIfAbsent(c.getRowId(), k -> new LinkedHashMap<>())
                    .put(
                            c.getColumnName(),
                            new ConditionColumnViewDto(
                                    c.getColumnName(),
                                    c.getColumnOperator(),
                                    c.getColumnValue(),
                                    c.getColumnType()));
        }
        return result;
    }

    private static List<ConditionDefDto> toDefDtos() {
        List<ConditionDefDto> list = new ArrayList<>();
        for (ConditionDef def : DataSelectorConditionDefs.all()) {
            list.add(
                    new ConditionDefDto(
                            def.name(),
                            def.columnName(),
                            def.label(),
                            def.type(),
                            def.required(),
                            def.singleLength(),
                            def.operators()));
        }
        return list;
    }

    private static String unescapeOperator(String ope) {
        if ("&gt;=".equals(ope)) {
            return ">=";
        }
        if ("&lt;=".equals(ope)) {
            return "<=";
        }
        return ope;
    }

    private static String newId() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private static String requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new WcsException("DATA_SELECTOR_REQUIRED", message);
        }
        return value.trim();
    }
}
