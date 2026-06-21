package com.worldline.wcs.web.casemanager.taskreassign.service;

import com.worldline.wcs.base.jpa.cases.CaseSumNew;
import com.worldline.wcs.base.jpa.cases.CaseSumNewRepository;
import com.worldline.wcs.base.jpa.reassignps.PsReasignHistory;
import com.worldline.wcs.base.jpa.reassignps.PsReasignHistoryRepository;
import com.worldline.wcs.base.jpa.task.RuTask;
import com.worldline.wcs.base.jpa.task.RuTaskRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.casemanager.taskreassign.dto.TaskReassignAssigneeOption;
import com.worldline.wcs.web.casemanager.taskreassign.dto.TaskReassignBatchRequest;
import com.worldline.wcs.web.casemanager.taskreassign.dto.TaskReassignBatchResult;
import com.worldline.wcs.web.casemanager.taskreassign.dto.TaskReassignCancelRequest;
import com.worldline.wcs.web.casemanager.taskreassign.dto.TaskReassignQueryRequest;
import com.worldline.wcs.web.casemanager.taskreassign.dto.TaskReassignRow;
import com.worldline.wcs.web.system.base.dto.PageInfo;
import com.worldline.wcs.web.system.base.dto.SearchCommonVO;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class TaskReassignService {

    private static final String DEFAULT_CASE_TYPE = "OUTSR_COLL";
    private static final Set<String> SELECTABLE_SCOPES = Set.of("PAGE", "ALL");

    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final RuTaskRepository ruTaskRepository;
    private final CaseSumNewRepository caseSumNewRepository;
    private final PsReasignHistoryRepository psReasignHistoryRepository;

    public TaskReassignService(
            NamedParameterJdbcTemplate jdbcTemplate,
            RuTaskRepository ruTaskRepository,
            CaseSumNewRepository caseSumNewRepository,
            PsReasignHistoryRepository psReasignHistoryRepository) {
        this.jdbcTemplate = jdbcTemplate;
        this.ruTaskRepository = ruTaskRepository;
        this.caseSumNewRepository = caseSumNewRepository;
        this.psReasignHistoryRepository = psReasignHistoryRepository;
    }

    @Transactional(readOnly = true)
    public PageInfo<TaskReassignRow> query(SearchCommonVO<TaskReassignQueryRequest> request) {
        int pageIndex = normalizePageIndex(request == null ? null : request.getPageIndex());
        int pageSize = normalizePageSize(request == null ? null : request.getPageSize());
        TaskReassignQueryRequest filters = request == null ? null : request.getFilters();
        MapSqlParameterSource params = new MapSqlParameterSource();
        String baseSql = buildListBaseSql(filters, params);
        long total = queryCount(baseSql, params);
        List<Map<String, Object>> rows = queryPage(baseSql, params, pageIndex, pageSize);
        List<TaskReassignRow> list = rows.stream().map(this::toRow).toList();
        return PageInfo.of(pageIndex, pageSize, total, list);
    }

    @Transactional(readOnly = true)
    public List<TaskReassignAssigneeOption> assignees(String caseType) {
        String normalizedCaseType = normalizeCaseType(caseType);
        return jdbcTemplate.queryForList("""
                select distinct area.USER_ID as value,
                       user_info.USER_NAME_CN as label
                  from CT_CSUSER_AREA area
                  join SM_USER user_info
                    on user_info.USER_ID = area.USER_ID
                 where area.TASK_CATEGORY = :caseType
                 order by user_info.USER_NAME_CN asc, area.USER_ID asc
                """, new MapSqlParameterSource("caseType", normalizedCaseType)).stream()
                .map(row -> new TaskReassignAssigneeOption(
                        asString(row.get("VALUE")),
                        asString(row.get("LABEL"))))
                .toList();
    }

    @Transactional
    public TaskReassignBatchResult reassign(String userId, TaskReassignBatchRequest request) {
        String normalizedUserId = requireText(userId, "X-User-Id 不能为空");
        String targetPsUserId = requireText(request == null ? null : request.targetPsUserId(), "目标专员不能为空");
        List<RuTask> tasks = resolveTasks(
                request == null ? null : request.taskIds(),
                request == null ? null : request.selectScope(),
                request == null ? null : request.filters());
        applyFollowUpPs(tasks, targetPsUserId, normalizedUserId, "R");
        return new TaskReassignBatchResult(tasks.size());
    }

    @Transactional
    public TaskReassignBatchResult cancel(String userId, TaskReassignCancelRequest request) {
        String normalizedUserId = requireText(userId, "X-User-Id 不能为空");
        List<RuTask> tasks = resolveTasks(
                request == null ? null : request.taskIds(),
                request == null ? null : request.selectScope(),
                request == null ? null : request.filters());
        applyFollowUpPs(tasks, null, normalizedUserId, "C");
        return new TaskReassignBatchResult(tasks.size());
    }

    private void applyFollowUpPs(List<RuTask> tasks, String targetPsUserId, String userId, String operationType) {
        if (tasks.isEmpty()) {
            throw new WcsException("TASK_REASSIGN_EMPTY", "未找到可处理的任务");
        }
        Map<String, CaseSumNew> caseMap = loadCaseMap(tasks);
        Date now = new Date();
        List<PsReasignHistory> histories = new ArrayList<>();
        for (RuTask task : tasks) {
            PsReasignHistory history = new PsReasignHistory();
            history.setId(uuidHex());
            history.setTaskId(task.getTaskId());
            history.setOrgPs(task.getFollowUpPs());
            history.setReasignTo(targetPsUserId);
            history.setReasignBy(userId);
            history.setReasignTime(now);
            history.setOperationType(operationType);
            CaseSumNew caseSumNew = caseMap.get(task.getCaseId());
            history.setOverdueDD(caseSumNew == null ? null : caseSumNew.getOverdueDD());
            histories.add(history);
            task.setFollowUpPs(targetPsUserId);
        }
        ruTaskRepository.saveAll(tasks);
        psReasignHistoryRepository.saveAll(histories);
    }

    private Map<String, CaseSumNew> loadCaseMap(List<RuTask> tasks) {
        Set<String> caseIds = tasks.stream()
                .map(RuTask::getCaseId)
                .filter(StringUtils::hasText)
                .collect(Collectors.toCollection(LinkedHashSet::new));
        Map<String, CaseSumNew> caseMap = new LinkedHashMap<>();
        if (caseIds.isEmpty()) {
            return caseMap;
        }
        for (CaseSumNew item : caseSumNewRepository.findAllById(caseIds)) {
            caseMap.put(item.getCaseId(), item);
        }
        return caseMap;
    }

    private List<RuTask> resolveTasks(List<String> taskIds, String selectScope, TaskReassignQueryRequest filters) {
        String normalizedScope = normalizeScope(selectScope);
        List<String> resolvedTaskIds = "ALL".equals(normalizedScope)
                ? resolveTaskIdsByFilters(filters)
                : normalizeTaskIds(taskIds);
        if (resolvedTaskIds.isEmpty()) {
            throw new WcsException("TASK_REASSIGN_EMPTY", "请选择需要处理的任务");
        }
        List<RuTask> tasks = ruTaskRepository.findAllById(resolvedTaskIds);
        if (tasks.isEmpty()) {
            throw new WcsException("TASK_REASSIGN_EMPTY", "未找到可处理的任务");
        }
        return tasks;
    }

    private List<String> resolveTaskIdsByFilters(TaskReassignQueryRequest filters) {
        MapSqlParameterSource params = new MapSqlParameterSource();
        String sql = buildTaskIdSql(filters, params);
        return jdbcTemplate.queryForList(sql, params, String.class);
    }

    private String buildTaskIdSql(TaskReassignQueryRequest filters, MapSqlParameterSource params) {
        return "select taskId from (" + buildListBaseSql(filters, params) + ")";
    }

    private String buildListBaseSql(TaskReassignQueryRequest filters, MapSqlParameterSource params) {
        StringBuilder sql = new StringBuilder("""
                select tt.TASK_ID as taskId,
                       cs.BUSINESS_PARTNER_NME as businessPartnerName,
                       cs.OVERDUE_DD as overdueDays,
                       cs.TOTAL_OD_AMT as totalOverdueAmount,
                       cs.CONTRACT_NO as contractNo,
                       tt.TASK_CATEGORY_NAME as taskCategoryName,
                       cs.STATE_NME as stateName,
                       cs.CITY_NME as cityName,
                       cr.REGION_NAME as regionName,
                       case
                           when su.USER_NAME_CN is not null then su.USER_NAME_CN
                           when pos.POSITION_NAME is not null then pos.POSITION_NAME
                           when psu.USER_NAME_CN is not null then psu.USER_NAME_CN
                           else ''
                       end as taskUserOrPositionName,
                       cs.LAST_COLLECTION_CODE as lastCollectionCode,
                       psu.USER_NAME_CN as followUpPsName
                  from TH_RU_TASK tt
                  join CM_CASE_SUM cs
                    on tt.CASE_ID = cs.CASE_ID
                  join TH_TASK_CATEGORY ttc
                    on tt.TASK_CATEGORY_ID = ttc.TASK_CATEGORY_ID
                  join CT_REGION cr
                    on cs.REGION_CDE = cr.REGION_CODE
             left join SM_USER su
                    on tt.USER_ID = su.USER_ID
             left join SM_POSITION pos
                    on tt.POSITION_ID = pos.POSITION_ID
             left join SM_USER psu
                    on tt.FOLLOW_UP_PS = psu.USER_ID
                 where tt.CLOSED_TIME is null
                   and ttc.CASE_TYPE_ID = :caseType
                """);
        params.addValue("caseType", normalizeCaseType(filters == null ? null : filters.caseType()));

        addLikeCondition(sql, params, "cs.BUSINESS_PARTNER_NME", "bpName", filters == null ? null : filters.bpName());
        addLikeCondition(sql, params, "cs.STATE_NME", "province", filters == null ? null : filters.province());
        addLikeCondition(sql, params, "cs.CITY_NME", "city", filters == null ? null : filters.city());
        addLikeCondition(sql, params, "cr.REGION_NAME", "region", filters == null ? null : filters.region());
        addLikeCondition(sql, params, "psu.USER_NAME_CN", "psName", filters == null ? null : filters.psName());
        addLikeCondition(sql, params, "cs.CONTRACT_NO", "contractNo", filters == null ? null : filters.contractNo());
        addTaskUserCondition(sql, params, filters == null ? null : filters.taskUser());

        String lastActionCode = trimToNull(filters == null ? null : filters.lastActionCode());
        if (lastActionCode != null) {
            sql.append(" and cs.LAST_COLLECTION_CODE = :lastActionCode ");
            params.addValue("lastActionCode", lastActionCode);
        }

        addRangeCondition(sql, params, "cs.OVERDUE_DD", "overdueDaysStart", "overdueDaysEnd",
                filters == null ? null : filters.overdueDaysStart(),
                filters == null ? null : filters.overdueDaysEnd(),
                true);
        addRangeCondition(sql, params, "cs.TOTAL_OD_AMT", "overdueAmountStart", "overdueAmountEnd",
                filters == null ? null : filters.overdueAmountStart(),
                filters == null ? null : filters.overdueAmountEnd(),
                false);

        sql.append(" order by tt.TASK_ID asc ");
        return sql.toString();
    }

    private void addLikeCondition(
            StringBuilder sql,
            MapSqlParameterSource params,
            String column,
            String paramName,
            String value) {
        String normalized = trimToNull(value);
        if (normalized == null) {
            return;
        }
        sql.append(" and ").append(column).append(" like :").append(paramName).append(' ');
        params.addValue(paramName, "%" + normalized + "%");
    }

    private void addRangeCondition(
            StringBuilder sql,
            MapSqlParameterSource params,
            String column,
            String startParam,
            String endParam,
            String startValue,
            String endValue,
            boolean integerMode) {
        String normalizedStart = trimToNull(startValue);
        String normalizedEnd = trimToNull(endValue);
        if (normalizedStart == null || normalizedEnd == null) {
            return;
        }
        Object start = integerMode ? Integer.valueOf(normalizedStart) : new BigDecimal(normalizedStart);
        Object end = integerMode ? Integer.valueOf(normalizedEnd) : new BigDecimal(normalizedEnd);
        sql.append(" and ").append(column).append(" between :").append(startParam).append(" and :").append(endParam).append(' ');
        params.addValue(startParam, start);
        params.addValue(endParam, end);
    }

    private void addTaskUserCondition(StringBuilder sql, MapSqlParameterSource params, String value) {
        String normalized = trimToNull(value);
        if (normalized == null) {
            return;
        }
        sql.append(" and (su.USER_NAME_CN like :taskUser or pos.POSITION_NAME like :taskUser) ");
        params.addValue("taskUser", "%" + normalized + "%");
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

    private TaskReassignRow toRow(Map<String, Object> row) {
        return new TaskReassignRow(
                asString(row.get("TASKID")),
                asString(row.get("BUSINESSPARTNERNAME")),
                asInteger(row.get("OVERDUEDAYS")),
                asString(row.get("TOTALOVERDUEAMOUNT")),
                asString(row.get("CONTRACTNO")),
                asString(row.get("TASKCATEGORYNAME")),
                asString(row.get("STATENAME")),
                asString(row.get("CITYNAME")),
                asString(row.get("REGIONNAME")),
                asString(row.get("TASKUSERORPOSITIONNAME")),
                asString(row.get("LASTCOLLECTIONCODE")),
                asString(row.get("FOLLOWUPPSNAME")));
    }

    private int normalizePageIndex(Integer pageIndex) {
        return pageIndex == null || pageIndex < 1 ? 1 : pageIndex;
    }

    private int normalizePageSize(Integer pageSize) {
        if (pageSize == null || pageSize < 1) {
            return 10;
        }
        return pageSize;
    }

    private String normalizeCaseType(String caseType) {
        String normalized = trimToNull(caseType);
        return normalized == null ? DEFAULT_CASE_TYPE : normalized;
    }

    private String normalizeScope(String selectScope) {
        String normalized = trimToNull(selectScope);
        if (normalized == null) {
            return "PAGE";
        }
        String upper = normalized.toUpperCase(Locale.ROOT);
        if (!SELECTABLE_SCOPES.contains(upper)) {
            throw new WcsException("TASK_REASSIGN_INVALID_SCOPE", "不支持的选择范围");
        }
        return upper;
    }

    private List<String> normalizeTaskIds(List<String> taskIds) {
        if (taskIds == null) {
            return List.of();
        }
        LinkedHashSet<String> normalized = new LinkedHashSet<>();
        for (String taskId : taskIds) {
            String value = trimToNull(taskId);
            if (value != null) {
                normalized.add(value);
            }
        }
        return List.copyOf(normalized);
    }

    private String requireText(String value, String message) {
        String normalized = trimToNull(value);
        if (normalized == null) {
            throw new WcsException("TASK_REASSIGN_INVALID_REQUEST", message);
        }
        return normalized;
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

    private Integer asInteger(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number number) {
            return number.intValue();
        }
        return Integer.valueOf(String.valueOf(value));
    }

    private String uuidHex() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
