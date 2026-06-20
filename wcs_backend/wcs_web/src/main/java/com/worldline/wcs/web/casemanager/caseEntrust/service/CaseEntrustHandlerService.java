package com.worldline.wcs.web.casemanager.caseEntrust.service;

import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.casemanager.caseEntrust.dto.CaseEntrustHandlerQueryRequest;
import com.worldline.wcs.web.casemanager.collectiontasks.dto.CollectionTaskNextTaskResponse;
import com.worldline.wcs.web.casemanager.caseEntrust.dto.CaseEntrustHandlerListItem;
import com.worldline.wcs.web.casemanager.caseEntrust.dto.CaseEntrustHandlerQueryResponse;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class CaseEntrustHandlerService {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public CaseEntrustHandlerService(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional(readOnly = true)
    public CaseEntrustHandlerQueryResponse query(String userId, String positionId, CaseEntrustHandlerQueryRequest request) {
        String normalizedUserId = requireText(userId, "X-User-Id 不能为空");
        String normalizedPositionId = requireText(positionId, "X-Position-Id 不能为空");
        int page = request == null || request.page() == null || request.page() < 1 ? 1 : request.page();
        int size = request == null || request.size() == null || request.size() < 1 ? 10 : request.size();
        MapSqlParameterSource params = baseParams(normalizedUserId, normalizedPositionId);
        String baseSql = buildBaseSql();
        long total = queryCount(baseSql, params);
        List<CaseEntrustHandlerListItem> list = queryPage(baseSql, params, page, size).stream()
                .map(this::toListItem)
                .toList();
        return new CaseEntrustHandlerQueryResponse(list, total, page, size);
    }

    @Transactional(readOnly = true)
    public CollectionTaskNextTaskResponse nextTask(String userId, String positionId, String currentTaskId) {
        String normalizedUserId = requireText(userId, "X-User-Id 不能为空");
        String normalizedPositionId = requireText(positionId, "X-Position-Id 不能为空");
        String normalizedCurrentTaskId = requireText(currentTaskId, "currentTaskId 不能为空");
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("""
                select task.TASK_ID as taskId,
                       task.TASK_CATEGORY_ID as taskCategoryId
                  from TH_RU_TASK task
                  join BD_CASE_ENTRUSTMENT ce on ce.TASK_ID = task.TASK_ID
                 where task.CLOSED_TIME is null
                   and task.IS_ENTRUSTMENT = 'Y'
                   and ce.VALID = 'Y'
                   and ce.POSITION_ID = :positionId
                   and ce.NEWUSER_ID = :userId
                 order by task.CREATE_TIME desc, task.TASK_ID desc
                """, baseParams(normalizedUserId, normalizedPositionId));
        if (rows.isEmpty()) {
            throw new WcsException("MY_COLLECTION_TASK_EMPTY", "当前没有可处理的代管任务");
        }
        int currentIndex = -1;
        for (int i = 0; i < rows.size(); i++) {
            if (Objects.equals(normalizedCurrentTaskId, asString(rows.get(i).get("TASKID")))) {
                currentIndex = i;
                break;
            }
        }
        Map<String, Object> nextRow = rows.get(currentIndex < 0 ? 0 : (currentIndex + 1) % rows.size());
        return new CollectionTaskNextTaskResponse(
                asString(nextRow.get("TASKID")),
                asString(nextRow.get("TASKCATEGORYID")),
                "USER");
    }

    private String buildBaseSql() {
        return """
                select task.TASK_ID as taskId,
                       task.TASK_CATEGORY_ID as taskCategoryId,
                       tc.TASK_CATEGORY_NAME_CN as taskCategoryName,
                       cc.CASE_ID as caseId,
                       to_char(cc.CONTRACT_ID) as contractId,
                       contract.EXTERNAL_CONTRACT_NBR as contractNo,
                       cc.BUSINESS_PARTNER_NME as bpName,
                       to_char(cc.OVERDUE_DD) as overdueDD,
                       to_char(cc.TOTAL_OD_AMT) as totalODAmt,
                       cc.STATE_NME as stateNme,
                       cc.CITY_NME as cityNme,
                       region.REGION_NAME as cityRegion,
                       ce.NEWUSER_ID as entrustmentUser,
                       to_char(task.CREATE_TIME, 'YYYY-MM-DD HH24:MI:SS') as createTime
                  from TH_RU_TASK task
                  join BD_CASE_ENTRUSTMENT ce on ce.TASK_ID = task.TASK_ID
                  join CM_CASE_SUM cc on cc.CASE_ID = task.CASE_ID
                  join CONTRACT contract on contract.CONTRACT_ID = cc.CONTRACT_ID
                  join TH_TASK_CATEGORY tc on tc.TASK_CATEGORY_ID = task.TASK_CATEGORY_ID
                  left join CT_REGION region on region.REGION_CODE = cc.REGION_CDE
                 where task.CLOSED_TIME is null
                   and task.IS_ENTRUSTMENT = 'Y'
                   and ce.VALID = 'Y'
                   and ce.POSITION_ID = :positionId
                   and ce.NEWUSER_ID = :userId
                 order by task.CREATE_TIME desc, task.TASK_ID desc
                """;
    }

    private List<Map<String, Object>> queryPage(String baseSql, MapSqlParameterSource params, int page, int size) {
        int startRow = (page - 1) * size;
        int endRow = startRow + size;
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

    private long queryCount(String baseSql, MapSqlParameterSource params) {
        Long total = jdbcTemplate.queryForObject("select count(1) from (" + baseSql + ")", params, Long.class);
        return total == null ? 0 : total;
    }

    private CaseEntrustHandlerListItem toListItem(Map<String, Object> row) {
        return new CaseEntrustHandlerListItem(
                asString(row.get("TASKID")),
                asString(row.get("TASKCATEGORYID")),
                asString(row.get("TASKCATEGORYNAME")),
                asString(row.get("CASEID")),
                asString(row.get("CONTRACTID")),
                asString(row.get("CONTRACTNO")),
                asString(row.get("BPNAME")),
                asString(row.get("OVERDUEDD")),
                asString(row.get("TOTALODAMT")),
                asString(row.get("STATENME")),
                asString(row.get("CITYNME")),
                asString(row.get("CITYREGION")),
                asString(row.get("ENTRUSTMENTUSER")),
                asString(row.get("CREATETIME")));
    }

    private MapSqlParameterSource baseParams(String userId, String positionId) {
        return new MapSqlParameterSource()
                .addValue("userId", userId)
                .addValue("positionId", positionId);
    }

    private String requireText(String value, String message) {
        String normalized = trimToNull(value);
        if (normalized == null) {
            throw new WcsException("MY_COLLECTION_TASK_INVALID_REQUEST", message);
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
        String text = String.valueOf(value);
        return trimToNull(text);
    }
}
