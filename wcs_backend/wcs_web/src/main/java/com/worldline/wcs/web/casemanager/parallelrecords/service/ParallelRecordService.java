package com.worldline.wcs.web.casemanager.parallelrecords.service;

import com.worldline.wcs.web.casemanager.parallelrecords.dto.ParallelRecordQueryRequest;
import com.worldline.wcs.web.casemanager.parallelrecords.dto.ParallelRecordRow;
import com.worldline.wcs.web.system.base.dto.PageInfo;
import com.worldline.wcs.web.system.base.dto.SearchCommonVO;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class ParallelRecordService {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public ParallelRecordService(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional(readOnly = true)
    public PageInfo<ParallelRecordRow> query(SearchCommonVO<ParallelRecordQueryRequest> request) {
        int pageIndex = Math.max(1, request == null ? 1 : request.getPageIndex());
        int pageSize = Math.max(0, request == null ? 10 : request.getPageSize());
        if (pageSize == 0) {
            pageSize = 1000;
        }

        ParallelRecordQueryRequest filters = request == null ? null : request.getFilters();
        String contractNo = trimToNull(filters == null ? null : filters.getContractNo());
        MapSqlParameterSource params = new MapSqlParameterSource();
        String baseSql = buildBaseSql(contractNo, params);
        long total = queryCount(baseSql, params);
        List<Map<String, Object>> rows = queryPage(baseSql, params, pageIndex, pageSize);
        Map<String, TaskViewTarget> viewTargets = loadViewTargets(rows);
        List<ParallelRecordRow> list = rows.stream()
                .map(row -> toRow(row, viewTargets.get(asString(row.get("CASEID")))))
                .toList();
        return PageInfo.of(pageIndex, pageSize, total, list);
    }

    private String buildBaseSql(String contractNo, MapSqlParameterSource params) {
        StringBuilder sql = new StringBuilder("""
                select pr.CASE_ID as caseId,
                       pr.PROC_INST_ID as procInstId,
                       c.CONTRACT_NO as contractNo,
                       pr.OLD_CASETYPE as oldCasetype,
                       pr.NEW_CASETYPE as newCasetype,
                       pr.NEW_CATEGORY_ID as newCategoryId,
                       pr.NEW_POSITION_ID as newPositionId,
                       pr.NEW_USER_ID as newUserId,
                       pr.PARALLEL_USER as parallelUser,
                       to_char(pr.PARALLEL_TIME, 'YYYY-MM-DD HH24:MI:SS') as parallelTime,
                       pr.MEMO as memo
                  from PARALLEL_RECORDS pr
                  join CM_CASE_SUM c on c.CASE_ID = pr.CASE_ID
                 where 1 = 1
                """);
        if (contractNo != null) {
            sql.append(" and (c.CONTRACT_NO = :contractNo or trim(c.CONTRACT_NO) = :contractNo) ");
            params.addValue("contractNo", contractNo);
        }
        sql.append(" order by pr.PARALLEL_TIME desc nulls last, pr.CASE_ID asc ");
        return sql.toString();
    }

    private long queryCount(String baseSql, MapSqlParameterSource params) {
        Long total = jdbcTemplate.queryForObject("select count(1) from (" + baseSql + ")", params, Long.class);
        return total == null ? 0 : total;
    }

    private List<Map<String, Object>> queryPage(String baseSql, MapSqlParameterSource params, int pageIndex, int pageSize) {
        int startRow = (pageIndex - 1) * pageSize;
        int endRow = startRow + pageSize;
        MapSqlParameterSource pageParams = new MapSqlParameterSource(params.getValues())
                .addValue("startRow", startRow)
                .addValue("endRow", endRow);
        String sql = """
                select * from (
                    select inner_query.*, rownum as rn
                      from (
                """ + baseSql + """
                      ) inner_query
                     where rownum <= :endRow
                )
                where rn > :startRow
                """;
        return jdbcTemplate.queryForList(sql, pageParams);
    }

    private Map<String, TaskViewTarget> loadViewTargets(List<Map<String, Object>> rows) {
        List<String> caseIds = rows.stream()
                .map(row -> asString(row.get("CASEID")))
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (caseIds.isEmpty()) {
            return Map.of();
        }
        List<Map<String, Object>> taskRows = jdbcTemplate.queryForList("""
                select task.CASE_ID as caseId,
                       task.TASK_ID as viewTaskId,
                       task.TASK_CATEGORY_ID as viewTaskCategoryId,
                       case when task.USER_ID is null then 'GROUP' else 'USER' end as viewType,
                       row_number() over (
                           partition by task.CASE_ID
                           order by nvl(task.LAST_UPDATE_TIME, task.CREATE_TIME) desc, task.TASK_ID desc
                       ) as rn
                  from TH_RU_TASK task
                 where task.CASE_ID in (:caseIds)
                   and task.CLOSED_TIME is null
                   and (task.IS_ENTRUSTMENT is null or task.IS_ENTRUSTMENT = 'N')
                """, new MapSqlParameterSource().addValue("caseIds", caseIds));

        Map<String, TaskViewTarget> targets = new LinkedHashMap<>();
        for (Map<String, Object> row : taskRows) {
            String caseId = asString(row.get("CASEID"));
            if (caseId == null || targets.containsKey(caseId)) {
                continue;
            }
            if (!Objects.equals("1", asString(row.get("RN")))) {
                continue;
            }
            String taskId = asString(row.get("VIEWTASKID"));
            if (taskId == null) {
                continue;
            }
            targets.put(caseId, new TaskViewTarget(
                    taskId,
                    asString(row.get("VIEWTASKCATEGORYID")),
                    asString(row.get("VIEWTYPE"))));
        }
        return targets;
    }

    private ParallelRecordRow toRow(Map<String, Object> row, TaskViewTarget viewTarget) {
        return new ParallelRecordRow(
                asString(row.get("CASEID")),
                asString(row.get("PROCINSTID")),
                asString(row.get("CONTRACTNO")),
                asString(row.get("OLDCASETYPE")),
                asString(row.get("NEWCASETYPE")),
                asString(row.get("NEWCATEGORYID")),
                asString(row.get("NEWPOSITIONID")),
                asString(row.get("NEWUSERID")),
                asString(row.get("PARALLELUSER")),
                asString(row.get("PARALLELTIME")),
                asString(row.get("MEMO")),
                viewTarget == null ? null : viewTarget.taskId(),
                viewTarget == null ? null : viewTarget.taskCategoryId(),
                viewTarget == null ? null : viewTarget.type(),
                viewTarget != null && StringUtils.hasText(viewTarget.taskId()));
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private String asString(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Collection<?> collection) {
            List<String> values = new ArrayList<>();
            for (Object item : collection) {
                if (item != null) {
                    values.add(String.valueOf(item));
                }
            }
            return values.isEmpty() ? null : String.join(",", values);
        }
        return String.valueOf(value);
    }

    private record TaskViewTarget(String taskId, String taskCategoryId, String type) {
    }
}
