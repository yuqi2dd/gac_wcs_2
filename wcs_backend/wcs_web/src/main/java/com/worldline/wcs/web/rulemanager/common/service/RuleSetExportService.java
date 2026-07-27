package com.worldline.wcs.web.rulemanager.common.service;

import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.rulemanager.common.domain.RuleSet;
import com.worldline.wcs.web.rulemanager.common.domain.RuleTable;
import com.worldline.wcs.web.rulemanager.common.dto.DecisionTableDto;
import com.worldline.wcs.web.rulemanager.common.dto.DecisionTableRowDto;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.springframework.stereotype.Service;

/** 规则集 Excel 导出（每决策表一个 sheet）。 */
@Service
public class RuleSetExportService {

    private final RuleSetAssemblyService assemblyService;

    public RuleSetExportService(RuleSetAssemblyService assemblyService) {
        this.assemblyService = assemblyService;
    }

    /** 导出当前规则集全部决策表为 .xls。 */
    public byte[] export(RuleSet ruleSet) {
        if (ruleSet.getTableMap() == null || ruleSet.getTableMap().isEmpty()) {
            throw new WcsException("RULE_NO_TABLE_TO_EXPORT", "无决策表可供导出");
        }
        try (HSSFWorkbook workbook = new HSSFWorkbook();
                ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            for (RuleTable table : assemblyService.sortedTables(ruleSet)) {
                DecisionTableDto grid = assemblyService.toDecisionTableDto(ruleSet, table.getKey());
                HSSFSheet sheet = workbook.createSheet(safeSheetName(table.getName()));
                HSSFRow header = sheet.createRow(0);
                int col = 0;
                for (var condition : grid.getConditionColumns()) {
                    header.createCell(col++).setCellValue(condition.getNote() != null ? condition.getNote() : "");
                }
                for (var result : grid.getResultColumns()) {
                    header.createCell(col++).setCellValue(result.getNote() != null ? result.getNote() : "");
                }
                int rowIdx = 1;
                for (DecisionTableRowDto row : grid.getRows()) {
                    HSSFRow excelRow = sheet.createRow(rowIdx++);
                    int c = 0;
                    for (String display : row.getConditionDisplays()) {
                        excelRow.createCell(c++).setCellValue(unescape(display));
                    }
                    for (String value : row.getResultValues()) {
                        excelRow.createCell(c++).setCellValue(value != null ? value : "");
                    }
                }
            }
            workbook.write(out);
            return out.toByteArray();
        } catch (IOException ex) {
            throw new WcsException("RULE_EXPORT_FAILED", "导出规则集失败", ex);
        }
    }

    private static String unescape(String value) {
        if (value == null) {
            return "";
        }
        String result = value;
        if (result.startsWith("&lt;")) {
            result = result.replaceFirst("&lt;", "<");
        }
        if (result.startsWith("&gt;")) {
            result = result.replaceFirst("&gt;", ">");
        }
        return result;
    }

    private static String safeSheetName(String name) {
        String sheet = name == null || name.isBlank() ? "sheet" : name;
        sheet = sheet.replaceAll("[\\\\/?*\\[\\]]", "_");
        return sheet.length() > 31 ? sheet.substring(0, 31) : sheet;
    }
}
