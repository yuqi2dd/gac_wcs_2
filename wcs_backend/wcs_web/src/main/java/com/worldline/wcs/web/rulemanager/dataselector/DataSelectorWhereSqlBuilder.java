package com.worldline.wcs.web.rulemanager.dataselector;

import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.base.service.time.SystemBusinessDateService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.regex.Pattern;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * 将条件列拼成 WHERE 片段，并在 CM_CASE_SUM 上试跑校验语法合法性。
 * <p>逻辑对齐旧 {@code DataSelectorRoleHelper#generateWhere}/{@code testWhereSQL}。
 */
@Component
public class DataSelectorWhereSqlBuilder {

    private static final Pattern TRAILING_DIGIT = Pattern.compile("[0-9]");
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter TIME_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final JdbcTemplate jdbcTemplate;
    private final SystemBusinessDateService businessDateService;

    public DataSelectorWhereSqlBuilder(
            JdbcTemplate jdbcTemplate, SystemBusinessDateService businessDateService) {
        this.jdbcTemplate = jdbcTemplate;
        this.businessDateService = businessDateService;
    }

    /**
     * 列名若以数字结尾则剥掉末位（如 OVERDUE_DD1 → OVERDUE_DD），再按类型生成谓词。
     */
    public String toPredicate(String columnName, String type, String operator, String value) {
        String sqlColumn = stripTrailingDigit(columnName);
        return generateWhere(type, value, sqlColumn, operator);
    }

    /**
     * 将多条谓词用 and 连接，并对整段 WHERE 做 CM_CASE_SUM 试跑。
     *
     * @return 不含 leading AND 的 where 片段
     */
    public String joinAndValidate(Iterable<String> predicates) {
        StringBuilder sb = new StringBuilder();
        for (String predicate : predicates) {
            if (predicate == null || predicate.isBlank()) {
                continue;
            }
            sb.append(" and ").append(predicate);
        }
        if (sb.length() < 5) {
            throw new WcsException("DATA_SELECTOR_EMPTY_WHERE", "至少需要一个有效条件");
        }
        // sb 以 " and " 开头，去掉前缀后得到纯 where 片段
        String where = sb.substring(5);
        testWhereSql(where);
        return where;
    }

    private static String stripTrailingDigit(String columnName) {
        if (columnName == null || columnName.isEmpty()) {
            return columnName;
        }
        char last = columnName.charAt(columnName.length() - 1);
        if (TRAILING_DIGIT.matcher(String.valueOf(last)).matches()) {
            return columnName.substring(0, columnName.length() - 1);
        }
        return columnName;
    }

    private String generateWhere(String type, String value, String column, String ope) {
        try {
            String trimmed = value == null ? "" : value.trim();
            String[] vals = trimmed.split(",");
            if ("Integer".equals(type) || "Long".equals(type)) {
                if ("between".equals(ope)) {
                    String v1 = vals[0].trim();
                    String v2 = vals[1].trim();
                    if (v1.isEmpty() || v2.isEmpty()) {
                        throw typeError(column);
                    }
                    return column
                            + " between "
                            + Integer.parseInt(v1)
                            + " and "
                            + Integer.parseInt(v2);
                }
                if (vals.length > 1) {
                    throw typeError(column);
                }
                return column + " " + ope + " " + Integer.parseInt(trimmed);
            }
            if ("Date".equals(type)) {
                if ("between".equals(ope)) {
                    LocalDate d1 = LocalDate.parse(vals[0].trim(), DATE_FMT);
                    LocalDate d2 = LocalDate.parse(vals[1].trim(), DATE_FMT);
                    return column
                            + " between '"
                            + DATE_FMT.format(d1)
                            + "' and '"
                            + DATE_FMT.format(d2)
                            + "' ";
                }
                if (vals.length > 1) {
                    throw typeError(column);
                }
                LocalDate d = LocalDate.parse(trimmed, DATE_FMT);
                return column + " " + ope + " '" + DATE_FMT.format(d) + "' ";
            }
            if ("BigDecimal".equals(type)) {
                if ("between".equals(ope)) {
                    BigDecimal dec1 = new BigDecimal(vals[0].trim());
                    BigDecimal dec2 = new BigDecimal(vals[1].trim());
                    return column + " between " + dec1 + " and " + dec2 + " ";
                }
                if (vals.length > 1) {
                    throw typeError(column);
                }
                return column + " " + ope + " " + new BigDecimal(trimmed);
            }
            if ("Timestamp".equals(type)) {
                if ("between".equals(ope)) {
                    String v1 = vals[0].trim();
                    String v2 = vals[1].trim();
                    if (v1.length() < 10) {
                        v1 = v1 + " 00:00:00";
                    }
                    if (v2.length() < 10) {
                        v2 = v2 + " 00:00:00";
                    }
                    return column
                            + " between '"
                            + normalizeTimestamp(v1)
                            + "' and '"
                            + normalizeTimestamp(v2)
                            + "' ";
                }
                if (vals.length > 1) {
                    throw typeError(column);
                }
                return column + " " + ope + " '" + normalizeTimestamp(trimmed) + "' ";
            }
            // String
            if ("TASK_STATUS_ID".equals(column)) {
                StringBuilder v = new StringBuilder();
                for (String raw : vals) {
                    String s = raw.trim();
                    if (s.isEmpty()) {
                        continue;
                    }
                    if ("0300".equals(s)) {
                        v.append(
                                " or (TASK_STATUS_ID='0300' or (date(TASK_NOTIFY_DATE)=':bizDate' and TASK_STATUS_ID='0410'))");
                    } else {
                        v.append(" or TASK_STATUS_ID='").append(s).append("'");
                    }
                }
                if (v.length() < 4) {
                    throw typeError(column);
                }
                return "(" + v.substring(4) + ")";
            }
            if ("in".equals(ope) || "not in".equals(ope)) {
                StringBuilder v = new StringBuilder();
                for (String raw : vals) {
                    String s = raw.trim();
                    if (!s.isEmpty()) {
                        v.append(",'").append(s).append("'");
                    }
                }
                if (v.length() < 1) {
                    throw typeError(column);
                }
                return column + " " + ope + " (" + v.substring(1) + ")";
            }
            if (vals.length > 1) {
                throw typeError(column);
            }
            return column + " " + ope + " '" + trimmed + "'";
        } catch (WcsException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new WcsException("DATA_SELECTOR_WHERE_ERROR", "条件表达式不合法", ex);
        }
    }

    private static String normalizeTimestamp(String value) {
        String v = value.trim();
        if (v.length() <= 10) {
            v = v + " 00:00:00";
        }
        // 用 LocalDateTime 解析校验格式
        java.time.LocalDateTime.parse(v, TIME_FMT);
        return TIME_FMT.format(java.time.LocalDateTime.parse(v, TIME_FMT));
    }

    private void testWhereSql(String whereSql) {
        try {
            String bizDate = businessDateService.businessDate().format(DATE_FMT);
            String sql =
                    "select 1 from CM_CASE_SUM where "
                            + whereSql
                            + " and rownum<2";
            sql = sql.replace(":bizDate", bizDate);
            jdbcTemplate.queryForList(sql);
        } catch (WcsException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new WcsException("DATA_SELECTOR_WHERE_ERROR", "条件表达式不合法，请检查运算符与取值", ex);
        }
    }

    private static WcsException typeError(String column) {
        return new WcsException("DATA_SELECTOR_TYPE_ERROR", "条件类型错误：" + column);
    }
}
