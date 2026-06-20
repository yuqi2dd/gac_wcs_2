package com.worldline.wcs.web.casemanager.collectiontasks.tabs.outsourcinginfo;

import com.worldline.wcs.base.jpa.system.Position;
import com.worldline.wcs.base.jpa.system.PositionRepository;
import com.worldline.wcs.base.model.WcsException;
import java.math.BigDecimal;
import java.sql.Timestamp;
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
public class OutsourcingInfoTabService {

    private static final String DATE_FORMAT = "yyyy-MM-dd";

    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final PositionRepository positionRepository;

    public OutsourcingInfoTabService(
            NamedParameterJdbcTemplate jdbcTemplate,
            PositionRepository positionRepository) {
        this.jdbcTemplate = jdbcTemplate;
        this.positionRepository = positionRepository;
    }

    @Transactional(readOnly = true)
    public OutsourcingInfoTabDto detail(String caseId, String positionId) {
        String normalizedCaseId = requireText(caseId, "caseId 不能为空");
        String normalizedPositionId = requireText(positionId, "positionId 不能为空");

        OutsourcingInfoCurrentDto current = loadCurrentOutsourcing(normalizedCaseId);
        boolean historyVisible = canViewHistory(normalizedPositionId);
        List<OutsourcingInfoHistoryRowDto> history = historyVisible
                ? loadHistory(normalizedCaseId)
                : List.of();

        return new OutsourcingInfoTabDto(current, historyVisible, history);
    }

    private OutsourcingInfoCurrentDto loadCurrentOutsourcing(String caseId) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("""
                select bai.agent_name currentOutsourcingCompany,
                       (case poc.plac_type when 'A' then '收全款' when 'O' then '收逾期款' else '收车' end) commitment,
                       poc.hand currentHand,
                       poc.plac_date placDate,
                       poc.due_date dueDate,
                       poc.plac_amount placAmount,
                       bai.contact_person outsourcingRepresentative,
                       bai.phone contactPhone,
                       poc.assign_overdue_dd assignOverdueDd,
                       poc.assign_person assignPerson
                  from pm_outsource_case poc
                  join bd_agent_infomation bai
                    on poc.position_id = bai.position_id
                 where poc.status = 'A'
                   and poc.case_id = :caseId
                """, params().addValue("caseId", caseId));
        if (rows.isEmpty()) {
            return emptyCurrent();
        }
        Map<String, Object> row = rows.get(0);
        return new OutsourcingInfoCurrentDto(
                get(row, "currentOutsourcingCompany"),
                get(row, "commitment"),
                get(row, "currentHand"),
                formatDate(rawValue(row, "placDate")),
                formatDate(rawValue(row, "dueDate")),
                stringValue(rawValue(row, "placAmount")),
                get(row, "outsourcingRepresentative"),
                get(row, "contactPhone"),
                get(row, "assignOverdueDd"),
                get(row, "assignPerson"));
    }

    private List<OutsourcingInfoHistoryRowDto> loadHistory(String caseId) {
        return jdbcTemplate.queryForList("""
                select bai.agent_name company,
                       (case poch.plac_type when 'A' then '收全款' when 'O' then '收逾期款' else '收车' end) commitment,
                       poch.hand hand,
                       poch.plac_date placDate,
                       poch.due_date dueDate,
                       poch.plac_amount placAmount,
                       poch.assign_overdue_dd assignOverdueDd,
                       poch.assign_person assignPerson
                  from pm_outsource_case_hs poch
                  join bd_agent_infomation bai
                    on poch.position_id = bai.position_id
                 where poch.case_id = :caseId
                 order by poch.plac_date asc
                """, params().addValue("caseId", caseId)).stream()
                .map(this::toHistoryRow)
                .toList();
    }

    private OutsourcingInfoHistoryRowDto toHistoryRow(Map<String, Object> row) {
        return new OutsourcingInfoHistoryRowDto(
                get(row, "company"),
                get(row, "commitment"),
                get(row, "hand"),
                formatDate(rawValue(row, "placDate")),
                formatDate(rawValue(row, "dueDate")),
                stringValue(rawValue(row, "placAmount")),
                get(row, "assignOverdueDd"),
                get(row, "assignPerson"));
    }

    private boolean canViewHistory(String positionId) {
        Position position = positionRepository.findById(positionId).orElse(null);
        return position != null && !"Y".equalsIgnoreCase(blank(position.getIsOutsource()));
    }

    private OutsourcingInfoCurrentDto emptyCurrent() {
        return new OutsourcingInfoCurrentDto(null, null, null, null, null, null, null, null, null, null);
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new WcsException("OUTSOURCING_INFO_BAD_REQUEST", message);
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

    private String formatDate(Object value) {
        if (value instanceof Timestamp timestamp) {
            return new SimpleDateFormat(DATE_FORMAT).format(timestamp);
        }
        if (value instanceof Date date) {
            return new SimpleDateFormat(DATE_FORMAT).format(date);
        }
        return value == null ? null : String.valueOf(value);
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

    private String blank(String value) {
        return value == null ? "" : value.trim();
    }
}
