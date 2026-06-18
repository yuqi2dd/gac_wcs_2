package com.worldline.wcs.web.casemanager.taskreminder.service;

import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.casemanager.taskreminder.dto.TaskReminderDeleteRequest;
import com.worldline.wcs.web.casemanager.taskreminder.dto.TaskReminderDetailDto;
import com.worldline.wcs.web.casemanager.taskreminder.dto.TaskReminderListItem;
import com.worldline.wcs.web.casemanager.taskreminder.dto.TaskReminderOpenRequest;
import com.worldline.wcs.web.casemanager.taskreminder.dto.TaskReminderQueryResponse;
import com.worldline.wcs.base.jpa.taskreminder.entity.RemindInfo;
import com.worldline.wcs.base.jpa.taskreminder.repository.RemindInfoRepository;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class TaskReminderService {

    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final RemindInfoRepository remindInfoRepository;

    public TaskReminderService(
            NamedParameterJdbcTemplate jdbcTemplate,
            RemindInfoRepository remindInfoRepository) {
        this.jdbcTemplate = jdbcTemplate;
        this.remindInfoRepository = remindInfoRepository;
    }

    @Transactional(readOnly = true)
    public TaskReminderQueryResponse query(String userId, String positionId, int page, int size) {
        String normalizedUserId = requireText(userId, "X-User-Id 涓嶈兘涓虹┖");
        String normalizedPositionId = requireText(positionId, "X-Position-Id 涓嶈兘涓虹┖");
        int normalizedPage = page < 1 ? 1 : page;
        int normalizedSize = size < 1 ? 10 : size;
        String baseSql = buildVisibleReminderBaseSql();
        MapSqlParameterSource params = visibleParams(normalizedUserId, normalizedPositionId);
        long total = queryCount(baseSql, params);
        List<TaskReminderListItem> items = queryPage(baseSql, params, normalizedPage, normalizedSize);
        return new TaskReminderQueryResponse(items, total, normalizedPage, normalizedSize);
    }

    @Transactional
    public TaskReminderDetailDto open(String userId, String positionId, TaskReminderOpenRequest request) {
        String normalizedUserId = requireText(userId, "X-User-Id 涓嶈兘涓虹┖");
        String normalizedPositionId = requireText(positionId, "X-Position-Id 涓嶈兘涓虹┖");
        String remindId = requireText(request == null ? null : request.remindId(), "remindId 涓嶈兘涓虹┖");
        assertVisibleRemindIds(normalizedUserId, normalizedPositionId, List.of(remindId));
        RemindInfo remindInfo = remindInfoRepository.findById(remindId)
                .orElseThrow(() -> new WcsException("TASK_REMINDER_NOT_FOUND", "Task reminder does not exist."));
        if (!Objects.equals("Y", trimToNull(remindInfo.getStatus()))) {
            remindInfo.setStatus("Y");
            remindInfo.setHandleDate(LocalDateTime.now());
            remindInfoRepository.save(remindInfo);
        }
        return new TaskReminderDetailDto(
                remindInfo.getRemindId(),
                trimToNull(remindInfo.getContent()),
                trimToNull(remindInfo.getStatus()));
    }

    @Transactional
    public void delete(String userId, String positionId, TaskReminderDeleteRequest request) {
        String normalizedUserId = requireText(userId, "X-User-Id 涓嶈兘涓虹┖");
        String normalizedPositionId = requireText(positionId, "X-Position-Id 涓嶈兘涓虹┖");
        List<String> remindIds = normalizeIds(request == null ? null : request.remindIds());
        if (remindIds.isEmpty()) {
            throw new WcsException("TASK_REMINDER_INVALID_REQUEST", "remindIds 涓嶈兘涓虹┖");
        }
        assertVisibleRemindIds(normalizedUserId, normalizedPositionId, remindIds);
        remindInfoRepository.deleteAllByIdInBatch(remindIds);
    }

    private void assertVisibleRemindIds(String userId, String positionId, List<String> remindIds) {
        Set<String> normalizedIds = new LinkedHashSet<>(remindIds);
        long existingCount = remindInfoRepository.countByRemindIdIn(normalizedIds);
        if (existingCount != normalizedIds.size()) {
            throw new WcsException("TASK_REMINDER_NOT_FOUND", "Task reminder does not exist.");
        }
        MapSqlParameterSource params = visibleParams(userId, positionId)
                .addValue("remindIds", normalizedIds);
        Long visibleCount = jdbcTemplate.queryForObject("""
                select count(1)
                  from BD_REMIND_INFO BRI
                 where BRI.REMIND_ID in (:remindIds)
                   and (
                        (BRI.MODULE_TYPE = 'user' and BRI.USER_ID = :userId and BRI.POSITION_ID = :positionId)
                     or (BRI.MODULE_TYPE = 'group' and BRI.POSITION_ID = :positionId)
                   )
                """, params, Long.class);
        if (visibleCount == null || visibleCount != normalizedIds.size()) {
            throw new WcsException("TASK_REMINDER_ACCESS_DENIED", "鎻愰啋涓嶅瓨鍦ㄦ垨鏃犳潈璁块棶");
        }
    }

    private long queryCount(String baseSql, MapSqlParameterSource params) {
        Long total = jdbcTemplate.queryForObject("select count(1) from (" + baseSql + ")", params, Long.class);
        return total == null ? 0 : total;
    }

    private List<TaskReminderListItem> queryPage(String baseSql, MapSqlParameterSource params, int page, int size) {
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
        return jdbcTemplate.queryForList(sql, pageParams).stream()
                .map(this::toListItem)
                .toList();
    }

    private TaskReminderListItem toListItem(Map<String, Object> row) {
        return new TaskReminderListItem(
                asString(row.get("REMINDID")),
                asString(row.get("CONTRACTNO")),
                asString(row.get("BUSINESSPARTNERNME")),
                asString(row.get("OVERDUEDD")),
                asString(row.get("TOTALODAMT")),
                asString(row.get("TASKCATEGORYNAME")),
                asString(row.get("TASKPOSITIONNAME")),
                asString(row.get("CREATEDATE")),
                asString(row.get("STATUS")));
    }

    private String buildVisibleReminderBaseSql() {
        return """
                select BRI.REMIND_ID as remindId,
                       CCS.CONTRACT_NO as contractNo,
                       CCS.BUSINESS_PARTNER_NME as businessPartnerNme,
                       to_char(CCS.OVERDUE_DD) as overdueDd,
                       to_char(CCS.TOTAL_OD_AMT) as totalOdAmt,
                       CR.QUE_CATEGORY_NME as taskCategoryName,
                       SP.POSITION_NAME as taskPositionName,
                       to_char(BRI.CREATE_DATE, 'YYYY-MM-DD HH24:MI:SS') as createDate,
                       BRI.STATUS as status
                  from BD_REMIND_INFO BRI
                  join CM_CASE_SUM CCS on BRI.CASE_ID = CCS.CASE_ID
                  join CT_REMIND CR on BRI.TASK_CATEGORY_ID = CR.QUE_CATEGORY
                  join SM_POSITION SP on BRI.TASK_POSITION_ID = SP.POSITION_ID
                 where (
                        (BRI.MODULE_TYPE = 'user' and BRI.USER_ID = :userId and BRI.POSITION_ID = :positionId)
                     or (BRI.MODULE_TYPE = 'group' and BRI.POSITION_ID = :positionId)
                 )
                 order by BRI.CREATE_DATE desc, BRI.STATUS asc
                """;
    }

    private MapSqlParameterSource visibleParams(String userId, String positionId) {
        return new MapSqlParameterSource()
                .addValue("userId", userId)
                .addValue("positionId", positionId);
    }

    private List<String> normalizeIds(List<String> remindIds) {
        if (remindIds == null) {
            return List.of();
        }
        return remindIds.stream()
                .map(this::trimToNull)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
    }

    private String requireText(String value, String message) {
        String normalized = trimToNull(value);
        if (normalized == null) {
            throw new WcsException("TASK_REMINDER_INVALID_REQUEST", message);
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

