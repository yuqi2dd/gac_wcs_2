package com.worldline.wcs.web.casemanager.collectiontasks.tabs.ddpayment;

import com.worldline.wcs.base.jpa.cases.CaseSumNew;
import com.worldline.wcs.base.jpa.cases.CaseSumNewRepository;
import com.worldline.wcs.base.model.WcsException;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class DdPaymentTabService {

    private static final String DATE_FORMAT = "yyyy-MM-dd";
    private static final String SUCCESS = "success";
    private static final String FAILURE = "failure";
    private static final String FAILURE_TRANSACTION_CODE = "00002";

    private final CaseSumNewRepository caseSumNewRepository;
    private final NamedParameterJdbcTemplate jdbcTemplate;

    public DdPaymentTabService(
            CaseSumNewRepository caseSumNewRepository,
            NamedParameterJdbcTemplate jdbcTemplate) {
        this.caseSumNewRepository = caseSumNewRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional(readOnly = true)
    public DdPaymentTabDto detail(String caseId, String deductionResult, String taskId, String taskCategoryId, String positionId) {
        CaseMeta caseMeta = loadCaseMeta(requireText(caseId, "caseId 不能为空"));
        String normalizedDeductionResult = normalizeDeductionResult(deductionResult);
        List<DdPaymentTabDto.DdPaymentRow> rows = FAILURE.equals(normalizedDeductionResult)
                ? queryFailureRows(caseMeta)
                : querySuccessRows(caseMeta);
        return new DdPaymentTabDto(normalizedDeductionResult, SUCCESS.equals(normalizedDeductionResult), rows);
    }

    @Transactional(readOnly = true)
    public DdPaymentExportResult export(String caseId, String deductionResult, String taskId, String taskCategoryId, String positionId) {
        CaseMeta caseMeta = loadCaseMeta(requireText(caseId, "caseId 不能为空"));
        String normalizedDeductionResult = normalizeDeductionResult(deductionResult);
        if (!SUCCESS.equals(normalizedDeductionResult)) {
            throw new WcsException("DD_PAYMENT_EXPORT_UNSUPPORTED", "当前筛选条件不支持导出");
        }

        List<DdPaymentTabDto.DdPaymentRow> rows = querySuccessRows(caseMeta);
        try (Workbook workbook = createWorkbook(rows); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            workbook.write(output);
            return new DdPaymentExportResult(buildFileName(caseMeta), output.toByteArray());
        } catch (Exception ex) {
            throw new WcsException("DD_PAYMENT_EXPORT_FAILED", "导出扣款流水失败");
        }
    }

    private List<DdPaymentTabDto.DdPaymentRow> querySuccessRows(CaseMeta caseMeta) {
        if (caseMeta.contractId() == null) {
            return List.of();
        }
        return jdbcTemplate.queryForList("""
                SELECT rp.receipt_dte AS valueDate,
                       rp.receipt_amt AS paymentAmount,
                       rp.drawer_nme AS payerName,
                       rp.bsb AS bankCode,
                       rp.account_nbr AS payerAccountNo,
                       pmc.payment_dsc AS deductionResult,
                       '' AS bankMemo,
                       rp.receipt_sts AS receiptStatus
                  FROM receivable_paid rp
                  LEFT JOIN PAYMENT_MODE_CODE pmc
                    ON pmc.payment_mode_cde = rp.payment_mode_cde
                  JOIN CONTRACT_RECEIVABLE_PAID crp
                    ON rp.RECEIPT_ID = crp.RECEIPT_ID
                 WHERE crp.CONTRACT_ID = :contractId
                   AND rp.RECEIPT_STS <> 'U'
                 ORDER BY rp.receipt_dte DESC
                """, params().addValue("contractId", caseMeta.contractId())).stream()
                .map(this::toRow)
                .toList();
    }

    private List<DdPaymentTabDto.DdPaymentRow> queryFailureRows(CaseMeta caseMeta) {
        if (!StringUtils.hasText(caseMeta.contractNo())) {
            return List.of();
        }
        return jdbcTemplate.queryForList("""
                SELECT VALUE_DTE AS valueDate,
                       PAYMENT_AMT AS paymentAmount,
                       PAYER_NME AS payerName,
                       payer_bank_cde AS bankCode,
                       PAYER_ACCOUNT_NBR AS payerAccountNo,
                       TRANSACTION_STS_CDE AS deductionResult,
                       COALESCE(sts_reason, error_dsc) AS bankMemo,
                       '' AS receiptStatus
                  FROM GIRO_FORMAT
                 WHERE CONTRACT_NBR = :contractNo
                   AND TRANSACTION_STS_CDE = :transactionStsCde
                 ORDER BY VALUE_DTE DESC
                """, params()
                .addValue("contractNo", caseMeta.contractNo())
                .addValue("transactionStsCde", FAILURE_TRANSACTION_CODE)).stream()
                .map(this::toRow)
                .toList();
    }

    private DdPaymentTabDto.DdPaymentRow toRow(Map<String, Object> row) {
        return new DdPaymentTabDto.DdPaymentRow(
                formatDate(rawValue(row, "VALUEDATE")),
                stringValue(rawValue(row, "PAYMENTAMOUNT")),
                stringValue(rawValue(row, "PAYERNAME")),
                stringValue(rawValue(row, "BANKCODE")),
                stringValue(rawValue(row, "PAYERACCOUNTNO")),
                stringValue(rawValue(row, "DEDUCTIONRESULT")),
                stringValue(rawValue(row, "BANKMEMO")),
                stringValue(rawValue(row, "RECEIPTSTATUS")));
    }

    private Workbook createWorkbook(List<DdPaymentTabDto.DdPaymentRow> rows) {
        Workbook workbook = new HSSFWorkbook();
        Sheet sheet = workbook.createSheet("DD Payment");
        sheet.createRow(0).createCell(0).setCellValue("扣款日期");
        sheet.getRow(0).createCell(1).setCellValue("扣款金额");
        sheet.getRow(0).createCell(2).setCellValue("还款人");
        sheet.getRow(0).createCell(3).setCellValue("银行编号");
        sheet.getRow(0).createCell(4).setCellValue("银行账号");
        sheet.getRow(0).createCell(5).setCellValue("扣款结果");
        sheet.getRow(0).createCell(6).setCellValue("银行备注");

        for (int index = 0; index < rows.size(); index++) {
            DdPaymentTabDto.DdPaymentRow row = rows.get(index);
            var excelRow = sheet.createRow(index + 1);
            excelRow.createCell(0).setCellValue(defaultString(row.valueDate()));
            excelRow.createCell(1).setCellValue(defaultString(row.paymentAmount()));
            excelRow.createCell(2).setCellValue(defaultString(row.payerName()));
            excelRow.createCell(3).setCellValue(defaultString(row.bankCode()));
            excelRow.createCell(4).setCellValue(defaultString(row.payerAccountNo()));
            excelRow.createCell(5).setCellValue(defaultString(resolveDisplayDeductionResult(row)));
            excelRow.createCell(6).setCellValue(defaultString(row.bankMemo()));
        }

        for (int columnIndex = 0; columnIndex < 7; columnIndex++) {
            sheet.autoSizeColumn(columnIndex);
        }
        return workbook;
    }

    private String resolveDisplayDeductionResult(DdPaymentTabDto.DdPaymentRow row) {
        return "DirectDeposit".equals(row.deductionResult()) ? "" : row.deductionResult();
    }

    private String buildFileName(CaseMeta caseMeta) {
        String raw = defaultString(caseMeta.contractNo());
        String name = defaultString(caseMeta.businessPartnerName());
        String base = raw.isEmpty() ? "dd-payment" : raw;
        if (!name.isEmpty()) {
            base = base + "_" + name;
        }
        return sanitizeFileName(base) + ".xls";
    }

    private String sanitizeFileName(String value) {
        if (!StringUtils.hasText(value)) {
            return "dd-payment";
        }
        return value.replaceAll("[\\\\/:*?\"<>|]", "_");
    }

    private CaseMeta loadCaseMeta(String caseId) {
        CaseSumNew caseSum = caseSumNewRepository.findById(caseId)
                .orElseThrow(() -> new WcsException("DD_PAYMENT_NOT_FOUND", "案件不存在"));
        return new CaseMeta(caseSum.getCaseId(), caseSum.getContractId(), caseSum.getContractNo(), caseSum.getBusinessPartnerName());
    }

    private String normalizeDeductionResult(String value) {
        String normalized = blankToNull(value);
        if (normalized == null || SUCCESS.equalsIgnoreCase(normalized)) {
            return SUCCESS;
        }
        if (FAILURE.equalsIgnoreCase(normalized)) {
            return FAILURE;
        }
        throw new WcsException("DD_PAYMENT_BAD_REQUEST", "deductionResult 仅支持 success 或 failure");
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new WcsException("DD_PAYMENT_BAD_REQUEST", message);
        }
        return value.trim();
    }

    private MapSqlParameterSource params() {
        return new MapSqlParameterSource();
    }

    private Object rawValue(Map<String, Object> row, String key) {
        if (row == null || key == null) {
            return null;
        }
        Object value = row.get(key);
        if (value == null) {
            value = row.get(key.toUpperCase(Locale.ROOT));
        }
        if (value == null) {
            value = row.get(key.toLowerCase(Locale.ROOT));
        }
        return value;
    }

    private String stringValue(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof BigDecimal decimal) {
            return decimal.stripTrailingZeros().toPlainString();
        }
        return String.valueOf(value);
    }

    private String formatDate(Object value) {
        if (value instanceof Date date) {
            return new SimpleDateFormat(DATE_FORMAT).format(date);
        }
        return value == null ? null : String.valueOf(value);
    }

    private String blankToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private String defaultString(String value) {
        return value == null ? "" : value;
    }

    private record CaseMeta(
            String caseId,
            Long contractId,
            String contractNo,
            String businessPartnerName) {
    }
}
