package com.worldline.wcs.web.tabpage.collectionhistory;

import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.tabpage.collectionhistory.CollectionHistoryDetailResponse.CollectionHistoryActionCodeDto;
import com.worldline.wcs.web.tabpage.collectionhistory.CollectionHistoryDetailResponse.CollectionHistoryItemDto;
import com.worldline.wcs.web.tabpage.collectionhistory.CollectionHistoryDetailResponse.CollectionHistoryMemoDto;
import com.worldline.wcs.web.tabpage.collectionhistory.CollectionHistoryDetailResponse.CollectionHistoryRuntimeDto;
import com.worldline.wcs.web.tabpage.collectionhistory.CollectionHistoryDetailResponse.CollectionHistoryTaskTraceDto;
import java.nio.charset.Charset;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class CollectionHistoryService {

    private static final Charset LEGACY_MEMO_CHARSET = Charset.forName("GBK");

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public CollectionHistoryService(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional(readOnly = true)
    public CollectionHistoryDetailResponse detail(
            String positionId,
            String caseId,
            String taskId,
            String taskCategoryId,
            String contractNo,
            String isCaseView,
            String userid,
            String actionCode,
            String memo,
            String collectionDate1,
            String collectionDate2) {
        String normalizedCaseId = requireText(caseId, "caseId 不能为空");
        boolean canViewOperator = !isOutsourcePosition(positionId);
        String normalizedDate1 = blankToNull(collectionDate1);
        String normalizedDate2 = blankToNull(collectionDate2);
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("caseId", normalizedCaseId)
                .addValue("userid", likeParam(userid))
                .addValue("actionCode", likeParam(actionCode))
                .addValue("memo", likeParam(memo))
                .addValue("collectionDate1", normalizedDate1)
                .addValue("collectionDate2", normalizedDate2);

        return new CollectionHistoryDetailResponse(
                new CollectionHistoryRuntimeDto(
                        normalizedCaseId,
                        blankToNull(taskId),
                        blankToNull(taskCategoryId),
                        blankToNull(contractNo),
                        blankToNull(isCaseView),
                        blankToNull(userid),
                        blankToNull(actionCode),
                        blankToNull(memo),
                        normalizedDate1,
                        normalizedDate2),
                loadLatestMemo(normalizedCaseId),
                queryActionCodeHistory(normalizedCaseId),
                queryCollectionHistory(params),
                canViewOperator ? queryTaskTrace(normalizedCaseId) : List.of(),
                canViewOperator);
    }

    @Transactional
    public void saveMemo(String userId, CollectionHistoryMemoRequest request) {
        String operator = requireText(userId, "X-User-Id 不能为空");
        String caseId = requireText(request == null ? null : request.caseId(), "caseId 不能为空");
        String memoContent = blankToNull(request == null ? null : request.memoContent());
        if (memoContent != null && memoContent.getBytes(LEGACY_MEMO_CHARSET).length > 600) {
            throw new WcsException("COLLECTION_HISTORY_MEMO_TOO_LONG", "案件 Memo 不能超过 300 个中文或 600 个英文字符");
        }

        Map<String, Object> latest = loadLatestMemoRow(caseId);
        Timestamp now = Timestamp.valueOf(LocalDateTime.now());
        if (latest == null) {
            jdbcTemplate.update("""
                    insert into BD_CASE_MEMO (MEMO_ID, CASE_ID, MEMO_CONTENT, CREATE_TIME, USER_ID)
                    values (replace(rawtohex(sys_guid()), '-', ''), :caseId, :memoContent, :createTime, :userId)
                    """, new MapSqlParameterSource()
                    .addValue("caseId", caseId)
                    .addValue("memoContent", memoContent)
                    .addValue("createTime", now)
                    .addValue("userId", operator));
            return;
        }

        jdbcTemplate.update("""
                update BD_CASE_MEMO
                   set MEMO_CONTENT = :memoContent,
                       CREATE_TIME = :createTime,
                       USER_ID = :userId
                 where MEMO_ID = :memoId
                """, new MapSqlParameterSource()
                .addValue("memoContent", memoContent)
                .addValue("createTime", now)
                .addValue("userId", operator)
                .addValue("memoId", asString(latest, "MEMOID")));
    }

    @Transactional
    public void deleteMemo(String caseId) {
        String normalizedCaseId = requireText(caseId, "caseId 不能为空");
        Map<String, Object> latest = loadLatestMemoRow(normalizedCaseId);
        if (latest == null) {
            return;
        }
        jdbcTemplate.update("""
                delete from BD_CASE_MEMO
                 where MEMO_ID = :memoId
                """, new MapSqlParameterSource().addValue("memoId", asString(latest, "MEMOID")));
    }

    private List<CollectionHistoryItemDto> queryCollectionHistory(MapSqlParameterSource params) {
        return jdbcTemplate.queryForList("""
                select o.COLLECTION_ID as collectionId,
                       to_char(o.CREATE_DATETIME, 'YYYY-MM-DD HH24:MI:SS') as createDatetime,
                       o.CONTACT_TYPE as contactType,
                       o.CONTACT_PERSON as contactPersonCode,
                       case o.CONTACT_PERSON
                           when 'UN' then '借款人'
                           when 'CUST' then '共同借款人'
                           when 'CUSTREF' then '担保人'
                           when 'CUSTGLO' then '实际还款人'
                           else o.CONTACT_PERSON
                       end as contactPersonName,
                       o.COLLECTION_CODE_NAME as collectionCodeName,
                       o.COLLECTION_RESULT as collectionResultCode,
                       o.COLLECTION_RESULT as collectionResultLabel,
                       o.COLLECTION_CODE_COMMENT as collectionCodeComment,
                       to_char(o.NOTIFY_TIME, 'YYYY-MM-DD HH24:MI:SS') as notifyTime,
                       to_char(o.COMMIT_AMOUNT) as commitAmount,
                       to_char(o.COMMIT_DATE, 'YYYY-MM-DD HH24:MI:SS') as commitDate,
                       o.CONTRACT_NO as contractNo,
                       o.COLLECTION_USER as collectionUser,
                       o.COLLECTION_COMMENT as collectionComment
                  from BD_CUST_COLLECTION o
                 where o.CASE_ID = :caseId
                   and (:userid is null or o.COLLECTION_USER like :userid)
                   and (:actionCode is null or o.COLLECTION_CODE_NAME like :actionCode)
                   and (:memo is null or o.COLLECTION_COMMENT like :memo)
                   and (:collectionDate1 is null or o.CREATE_DATETIME >= to_date(:collectionDate1, 'YYYY-MM-DD'))
                   and (:collectionDate2 is null or o.CREATE_DATETIME < to_date(:collectionDate2, 'YYYY-MM-DD') + 1)
                 order by o.CREATE_DATETIME desc
                """, params).stream()
                .map(row -> new CollectionHistoryItemDto(
                        asString(row, "COLLECTIONID"),
                        asString(row, "CREATEDATETIME"),
                        asString(row, "CONTACTTYPE"),
                        asString(row, "CONTACTPERSONCODE"),
                        asString(row, "CONTACTPERSONNAME"),
                        asString(row, "COLLECTIONCODENAME"),
                        asString(row, "COLLECTIONRESULTCODE"),
                        asString(row, "COLLECTIONRESULTLABEL"),
                        asString(row, "COLLECTIONCODECOMMENT"),
                        asString(row, "NOTIFYTIME"),
                        asString(row, "COMMITAMOUNT"),
                        asString(row, "COMMITDATE"),
                        asString(row, "CONTRACTNO"),
                        asString(row, "COLLECTIONUSER"),
                        asString(row, "COLLECTIONCOMMENT")))
                .toList();
    }

    private List<CollectionHistoryActionCodeDto> queryActionCodeHistory(String caseId) {
        return jdbcTemplate.queryForList("""
                select COLLECTION_USER as collectionUser,
                       COLLECTION_CODE_NAME as collectionCodeName,
                       COLLECTION_CODE_COMMENT as collectionCodeComment,
                       to_char(COMMIT_DATE, 'YYYY-MM-DD HH24:MI:SS') as commitDate
                  from BD_SYS_COLLECTION
                 where CASE_ID = :caseId
                 order by COMMIT_DATE desc nulls last, COLLECTION_ID desc
                """, new MapSqlParameterSource().addValue("caseId", caseId)).stream()
                .map(row -> new CollectionHistoryActionCodeDto(
                        asString(row, "COLLECTIONUSER"),
                        asString(row, "COLLECTIONCODENAME"),
                        asString(row, "COLLECTIONCODECOMMENT"),
                        asString(row, "COMMITDATE")))
                .toList();
    }

    private List<CollectionHistoryTaskTraceDto> queryTaskTrace(String caseId) {
        return jdbcTemplate.queryForList("""
                select tt.USER_ID as userId,
                       tt.HANDLER as handler,
                       case
                           when tt.IS_ENTRUSTMENT = 'Y' and be.VALID = 'Y' then be.NEWUSER_ID
                           else null
                       end as entrustmentUser,
                       tt.TASK_CATEGORY_ID as taskCategoryId,
                       tt.TASK_CATEGORY_NAME as taskCategoryName,
                       sp.POSITION_NAME as positionName,
                       tt.CREATE_TYPE as createType,
                       case tt.CREATE_TYPE
                           when 'S' then 'System'
                           when 'M' then 'ManualAssign'
                           else tt.CREATE_TYPE
                       end as createTypeLabel,
                       to_char(tt.CREATE_TIME, 'YYYY-MM-DD HH24:MI:SS') as createTime,
                       to_char(tt.CLOSED_TIME, 'YYYY-MM-DD HH24:MI:SS') as closedTime,
                       tt.FOLLOW_UP_PS as followUpPs
                  from TH_RU_TASK tt
                  left join SM_POSITION sp on tt.POSITION_ID = sp.POSITION_ID
                  left join BD_CASE_ENTRUSTMENT be on tt.TASK_ID = be.TASK_ID
                 where tt.CASE_ID = :caseId
                 order by tt.CREATE_TIME desc
                """, new MapSqlParameterSource().addValue("caseId", caseId)).stream()
                .map(row -> new CollectionHistoryTaskTraceDto(
                        asString(row, "USERID"),
                        asString(row, "HANDLER"),
                        firstNonBlank(asString(row, "ENTRUSTMENTUSER"), asString(row, "FOLLOWUPPS")),
                        asString(row, "TASKCATEGORYID"),
                        asString(row, "TASKCATEGORYNAME"),
                        asString(row, "POSITIONNAME"),
                        asString(row, "CREATETYPE"),
                        asString(row, "CREATETYPELABEL"),
                        asString(row, "CREATETIME"),
                        asString(row, "CLOSEDTIME"),
                        asString(row, "FOLLOWUPPS")))
                .toList();
    }

    private CollectionHistoryMemoDto loadLatestMemo(String caseId) {
        Map<String, Object> row = loadLatestMemoRow(caseId);
        if (row == null) {
            return null;
        }
        return new CollectionHistoryMemoDto(
                asString(row, "MEMOID"),
                asString(row, "MEMOCONTENT"),
                asString(row, "USERID"),
                asString(row, "CREATETIME"));
    }

    private Map<String, Object> loadLatestMemoRow(String caseId) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("""
                select MEMO_ID as memoId,
                       MEMO_CONTENT as memoContent,
                       USER_ID as userId,
                       to_char(CREATE_TIME, 'YYYY-MM-DD HH24:MI:SS') as createTime
                  from (
                        select m.*,
                               row_number() over(order by m.CREATE_TIME desc, m.MEMO_ID desc) as rn
                          from BD_CASE_MEMO m
                         where m.CASE_ID = :caseId
                  )
                 where rn = 1
                """, new MapSqlParameterSource().addValue("caseId", caseId));
        return rows.isEmpty() ? null : rows.get(0);
    }

    private boolean isOutsourcePosition(String positionId) {
        if (!StringUtils.hasText(positionId)) {
            return false;
        }
        try {
            String flag = jdbcTemplate.queryForObject("""
                    select IS_OUTSOURCE
                      from SM_POSITION
                     where POSITION_ID = :positionId
                    """, new MapSqlParameterSource().addValue("positionId", positionId), String.class);
            return "Y".equalsIgnoreCase(blankToNull(flag));
        } catch (EmptyResultDataAccessException ex) {
            return false;
        }
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new WcsException("COLLECTION_HISTORY_INVALID_REQUEST", message);
        }
        return value.trim();
    }

    private String blankToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private String likeParam(String value) {
        return StringUtils.hasText(value) ? "%" + value.trim() + "%" : null;
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (StringUtils.hasText(value)) {
                return value.trim();
            }
        }
        return null;
    }

    private String asString(Map<String, Object> row, String key) {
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
        return Objects.toString(value, null);
    }
}
