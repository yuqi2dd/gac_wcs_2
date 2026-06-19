package com.worldline.wcs.web.casemanager.collectiontasks.tabs.repaymentplan;

import com.worldline.wcs.base.jpa.cases.CaseSumNew;
import com.worldline.wcs.base.jpa.cases.CaseSumNewRepository;
import com.worldline.wcs.base.model.WcsException;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class RepaymentPlanTabService {

    private static final String DATE_FORMAT = "yyyy-MM-dd";

    private final CaseSumNewRepository caseSumNewRepository;
    private final NamedParameterJdbcTemplate jdbcTemplate;

    public RepaymentPlanTabService(
            CaseSumNewRepository caseSumNewRepository,
            NamedParameterJdbcTemplate jdbcTemplate) {
        this.caseSumNewRepository = caseSumNewRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional(readOnly = true)
    public RepaymentPlanTabDto detail(String caseId, String taskId, String taskCategoryId, String positionId) {
        String normalizedCaseId = requireText(caseId, "caseId 不能为空");
        CaseSumNew caseSum = caseSumNewRepository.findById(normalizedCaseId)
                .orElseThrow(() -> new WcsException("REPAYMENT_PLAN_NOT_FOUND", "案件不存在"));
        if (caseSum.getContractId() == null) {
            return new RepaymentPlanTabDto(List.of());
        }

        List<RepaymentPlanTabDto.RepaymentPlanRow> rows = jdbcTemplate.queryForList("""
                SELECT rp.rental_id AS rentalId,
                       rp.due_dte AS paymentDate,
                       ras.principal_amt AS principalSettledAmt,
                       ras.interest_amt AS interestSettledAmt,
                       ras.monthly_interest_amt AS monthlyInterestAmt,
                       ras.compound_interest_amt AS compoundInterestAmt,
                       rp.rental_amt AS rentalAmt,
                       rp.settle_amt AS settleAmt,
                       ras.principal_outstanding_amt AS principalOutstandingAmt,
                       (SELECT max(rt.execution_dte)
                          FROM rental_trans rt
                         WHERE rt.contract_id = rp.contract_id
                           AND rt.rental_id = rp.rental_id) AS actualPaymentDate,
                       (SELECT sum(ro.overdue_dd)
                          FROM rental_overdue ro
                         WHERE ro.contract_id = rp.contract_id
                           AND ro.rental_id = rp.rental_id) AS overdueDays
                  FROM repayment_plan rp
                  LEFT JOIN rental_amortization_schedule ras
                    ON rp.contract_id = ras.contract_id
                   AND rp.rental_id = ras.rental_id
                 WHERE rp.contract_id = :contractId
                 ORDER BY rp.rental_id
                """, params().addValue("contractId", caseSum.getContractId())).stream()
                .map(this::toRow)
                .toList();
        return new RepaymentPlanTabDto(rows);
    }

    private RepaymentPlanTabDto.RepaymentPlanRow toRow(Map<String, Object> row) {
        return new RepaymentPlanTabDto.RepaymentPlanRow(
                get(row, "RENTALID"),
                formatDate(rawValue(row, "PAYMENTDATE")),
                stringValue(rawValue(row, "PRINCIPALSETTLEDAMT")),
                stringValue(rawValue(row, "INTERESTSETTLEDAMT")),
                stringValue(rawValue(row, "MONTHLYINTERESTAMT")),
                stringValue(rawValue(row, "COMPOUNDINTERESTAMT")),
                stringValue(rawValue(row, "RENTALAMT")),
                stringValue(rawValue(row, "SETTLEAMT")),
                stringValue(rawValue(row, "PRINCIPALOUTSTANDINGAMT")),
                formatDate(rawValue(row, "ACTUALPAYMENTDATE")),
                stringValue(rawValue(row, "OVERDUEDAYS")));
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new WcsException("REPAYMENT_PLAN_BAD_REQUEST", message);
        }
        return value.trim();
    }

    private MapSqlParameterSource params() {
        return new MapSqlParameterSource();
    }

    private String get(Map<String, Object> row, String key) {
        return stringValue(rawValue(row, key));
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
}
